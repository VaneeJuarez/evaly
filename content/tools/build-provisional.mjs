#!/usr/bin/env node
/**
 * Genera el contenido provisional de evaly a partir de content/provisional/bank.json:
 *   1. (con --audio) los audios WAV con Piper, en content/audio/provisional/
 *   2. la migración service/src/main/resources/db/migration/V3__provisional_content.sql,
 *      con las duraciones medidas de los WAV.
 *
 * Uso (desde la raíz del repositorio):
 *   PIPER_BIN=/ruta/piper PIPER_VOICES=/ruta/voces node content/tools/build-provisional.mjs --audio
 *   node content/tools/build-provisional.mjs          # solo regenera el SQL con los WAV existentes
 *
 * Importante: una vez aplicada en un entorno, la migración V3 NO debe cambiar (Flyway valida su checksum).
 * Para corregir contenido ya desplegado, crea una migración nueva.
 */
import { spawnSync } from 'node:child_process';
import { mkdirSync, readFileSync, writeFileSync, existsSync, rmSync } from 'node:fs';
import { dirname, join, resolve } from 'node:path';
import { fileURLToPath } from 'node:url';

const ROOT = resolve(dirname(fileURLToPath(import.meta.url)), '..', '..');
const BANK = join(ROOT, 'content', 'provisional', 'bank.json');
const AUDIO_DIR = join(ROOT, 'content', 'audio', 'provisional');
const SQL_OUT = join(ROOT, 'service', 'src', 'main', 'resources', 'db', 'migration', 'V3__provisional_content.sql');

const VOICES = { F: 'en_US-lessac-medium.onnx', M: 'en_US-ryan-medium.onnx' };
const LEAD_IN_MS = 400;     // silencio al inicio de cada audio
const TURN_GAP_MS = 600;    // silencio entre turnos de una conversación

const bank = JSON.parse(readFileSync(BANK, 'utf8'));
const withAudio = process.argv.includes('--audio');

// ---------- WAV ----------

function readWav(path) {
  const buf = readFileSync(path);
  if (buf.toString('ascii', 0, 4) !== 'RIFF' || buf.toString('ascii', 8, 12) !== 'WAVE') {
    throw new Error(`${path} no es un WAV`);
  }
  let offset = 12;
  let fmt = null;
  while (offset + 8 <= buf.length) {
    const id = buf.toString('ascii', offset, offset + 4);
    const size = buf.readUInt32LE(offset + 4);
    if (id === 'fmt ') {
      fmt = {
        channels: buf.readUInt16LE(offset + 10),
        sampleRate: buf.readUInt32LE(offset + 12),
        bitsPerSample: buf.readUInt16LE(offset + 22),
      };
    } else if (id === 'data') {
      return { fmt, data: buf.subarray(offset + 8, offset + 8 + size) };
    }
    offset += 8 + size + (size % 2);
  }
  throw new Error(`${path}: sin bloque de datos`);
}

function writeWav(path, fmt, data) {
  const header = Buffer.alloc(44);
  const blockAlign = fmt.channels * fmt.bitsPerSample / 8;
  header.write('RIFF', 0, 'ascii');
  header.writeUInt32LE(36 + data.length, 4);
  header.write('WAVE', 8, 'ascii');
  header.write('fmt ', 12, 'ascii');
  header.writeUInt32LE(16, 16);
  header.writeUInt16LE(1, 20); // PCM
  header.writeUInt16LE(fmt.channels, 22);
  header.writeUInt32LE(fmt.sampleRate, 24);
  header.writeUInt32LE(fmt.sampleRate * blockAlign, 28);
  header.writeUInt16LE(blockAlign, 32);
  header.writeUInt16LE(fmt.bitsPerSample, 34);
  header.write('data', 36, 'ascii');
  header.writeUInt32LE(data.length, 40);
  writeFileSync(path, Buffer.concat([header, data]));
}

function silence(fmt, ms) {
  const blockAlign = fmt.channels * fmt.bitsPerSample / 8;
  return Buffer.alloc(Math.round(fmt.sampleRate * ms / 1000) * blockAlign);
}

function durationSeconds(path) {
  const { fmt, data } = readWav(path);
  return data.length / (fmt.sampleRate * fmt.channels * fmt.bitsPerSample / 8);
}

// ---------- Piper ----------

function synthesize(lines, outPath) {
  const piper = process.env.PIPER_BIN;
  const voicesDir = process.env.PIPER_VOICES;
  if (!piper || !voicesDir) throw new Error('Define PIPER_BIN y PIPER_VOICES para generar audio.');
  const tmp = join(AUDIO_DIR, '.tmp');
  mkdirSync(tmp, { recursive: true });
  const chunks = [];
  let fmt = null;
  lines.forEach((line, i) => {
    const part = join(tmp, `part-${i}.wav`);
    const result = spawnSync(piper, ['--model', join(voicesDir, VOICES[line.voice]), '--output_file', part],
      { input: line.text, encoding: 'utf8' });
    if (result.status !== 0) throw new Error(`Piper falló: ${result.stderr}`);
    const wav = readWav(part);
    if (fmt && (fmt.sampleRate !== wav.fmt.sampleRate || fmt.channels !== wav.fmt.channels)) {
      throw new Error('Las voces tienen formatos distintos; no se pueden unir.');
    }
    fmt = wav.fmt;
    chunks.push(silence(fmt, i === 0 ? LEAD_IN_MS : TURN_GAP_MS), wav.data);
  });
  chunks.push(silence(fmt, LEAD_IN_MS));
  writeWav(outPath, fmt, Buffer.concat(chunks));
  rmSync(tmp, { recursive: true, force: true });
}

// ---------- SQL ----------

const q = (v) => (v === null || v === undefined) ? 'NULL'
  : `'${String(v).replace(/\\/g, '\\\\').replace(/'/g, "''")}'`;
const level = (code) => `(SELECT id FROM exam_levels WHERE code = ${q(code)})`;
const LETTERS = 'ABCDEFGH';

function optionRows(questionCode, options, answer) {
  return options.map((text, i) =>
    `((SELECT id FROM questions WHERE code = ${q(questionCode)}), ${q(LETTERS[i])}, ${q(text)}, ${i === answer ? 'TRUE' : 'FALSE'}, ${i + 1})`);
}

function questionInsert({ code, levelCode, section, part, type, stem, explanation, audioCode, passageCode, groupOrder, shuffle }) {
  return `INSERT INTO questions (code, level_id, section, part, question_type, stem, explanation, listening_audio_id, reading_passage_id, group_order, shuffle_options, content_source, active) VALUES (`
    + `${q(code)}, ${level(levelCode)}, ${q(section)}, ${q(part)}, ${q(type)}, ${q(stem)}, ${q(explanation)}, `
    + `${audioCode ? `(SELECT id FROM listening_audios WHERE code = ${q(audioCode)})` : 'NULL'}, `
    + `${passageCode ? `(SELECT id FROM reading_passages WHERE code = ${q(passageCode)})` : 'NULL'}, `
    + `${groupOrder}, ${shuffle ? 'TRUE' : 'FALSE'}, 'PROVISIONAL', TRUE);`;
}

const out = [];
const options = [];
out.push('-- CONTENIDO PROVISIONAL DE PRUEBA, generado por content/tools/build-provisional.mjs');
out.push('-- a partir de content/provisional/bank.json. No es material oficial de TOEFL ni de ETS.');
out.push('-- No edites este archivo a mano. Una vez aplicado en un entorno, no lo cambies: crea otra migración.');
out.push('');

if (withAudio) mkdirSync(AUDIO_DIR, { recursive: true });

out.push('-- Listening');
for (const item of bank.listening) {
  const file = join(AUDIO_DIR, `${item.code}.wav`);
  if (withAudio) synthesize(item.lines, file);
  if (!existsSync(file)) throw new Error(`Falta ${file}. Ejecuta con --audio.`);
  const transcript = item.lines.map((l) => (item.lines.length > 1 ? `${l.voice === 'F' ? 'Woman' : 'Man'}: ` : '') + l.text).join('\n');
  out.push(`INSERT INTO listening_audios (code, level_id, part, file_path, mime_type, duration_seconds, transcript, content_source, active) VALUES (`
    + `${q(item.code)}, ${level(item.level)}, ${q(item.part)}, ${q(`provisional/${item.code}.wav`)}, 'audio/wav', `
    + `${durationSeconds(file).toFixed(2)}, ${q(transcript)}, 'PROVISIONAL', TRUE);`);
  item.questions.forEach((question, i) => {
    const code = `${item.code}-Q${i + 1}`;
    out.push(questionInsert({ code, levelCode: item.level, section: 'LISTENING', part: item.part, type: question.type,
      stem: question.stem, explanation: question.explanation, audioCode: item.code, groupOrder: i + 1, shuffle: true }));
    options.push(...optionRows(code, question.options, question.answer));
  });
}

out.push('', '-- Grammar');
for (const item of bank.grammar) {
  // Error Identification: las opciones son los segmentos de la oración, en orden; no se mezclan.
  const shuffle = item.part !== 'ERROR_IDENTIFICATION';
  out.push(questionInsert({ code: item.code, levelCode: item.level, section: 'GRAMMAR', part: item.part, type: item.part,
    stem: item.stem, explanation: item.explanation, groupOrder: 1, shuffle }));
  options.push(...optionRows(item.code, item.options, item.answer));
}

out.push('', '-- Reading');
for (const item of bank.reading) {
  out.push(`INSERT INTO reading_passages (code, level_id, title, content, content_source, active) VALUES (`
    + `${q(item.code)}, ${level(item.level)}, ${q(item.title)}, ${q(item.content)}, 'PROVISIONAL', TRUE);`);
  item.questions.forEach((question, i) => {
    const code = `${item.code}-Q${i + 1}`;
    out.push(questionInsert({ code, levelCode: item.level, section: 'READING', part: 'READING_PASSAGE', type: question.type,
      stem: question.stem, explanation: question.explanation, passageCode: item.code, groupOrder: i + 1, shuffle: true }));
    options.push(...optionRows(code, question.options, question.answer));
  });
}

out.push('', '-- Opciones de respuesta');
for (let i = 0; i < options.length; i += 50) {
  out.push('INSERT INTO question_options (question_id, label, option_text, is_correct, display_order) VALUES');
  out.push(options.slice(i, i + 50).join(',\n') + ';');
}

out.push('', '-- Speaking (tiempos de preparación y respuesta provisionales, §7.3)');
for (const task of bank.speaking) {
  let audioPath = null;
  let audioSeconds = null;
  if (task.taskType === 'READ_ALOUD') {
    const file = join(AUDIO_DIR, `${task.code}.wav`);
    if (withAudio) synthesize([{ voice: task.voice, text: task.readingText }], file);
    if (!existsSync(file)) throw new Error(`Falta ${file}. Ejecuta con --audio.`);
    audioPath = `provisional/${task.code}.wav`;
    audioSeconds = durationSeconds(file).toFixed(2);
  }
  out.push(`INSERT INTO speaking_tasks (code, level_id, task_number, task_type, prompt, reading_text, reference_audio_path, reference_audio_seconds, prep_seconds, response_seconds, keywords, content_source, active) VALUES (`
    + `${q(task.code)}, ${level(task.level)}, ${task.taskNumber}, ${q(task.taskType)}, ${q(task.prompt)}, ${q(task.readingText ?? null)}, `
    + `${q(audioPath)}, ${audioSeconds ?? 'NULL'}, 30, 60, ${q(task.keywords.length ? task.keywords.join(',') : null)}, 'PROVISIONAL', TRUE);`);
}

writeFileSync(SQL_OUT, out.join('\n') + '\n', 'utf8');
console.log(`SQL: ${SQL_OUT}`);
console.log(`Listening: ${bank.listening.length} audios · Grammar: ${bank.grammar.length} · Reading: ${bank.reading.length} pasajes · Speaking: ${bank.speaking.length} tareas`);
