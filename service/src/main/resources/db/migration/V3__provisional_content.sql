-- CONTENIDO PROVISIONAL DE PRUEBA, generado por content/tools/build-provisional.mjs
-- a partir de content/provisional/bank.json. No es material oficial de TOEFL ni de ETS.
-- No edites este archivo a mano. Una vez aplicado en un entorno, no lo cambies: crea otra migración.

-- Listening
INSERT INTO listening_audios (code, level_id, part, file_path, mime_type, duration_seconds, transcript, content_source, active) VALUES ('L1-LA-01', (SELECT id FROM exam_levels WHERE code = 'LEVEL_1'), 'LISTENING_A', 'provisional/L1-LA-01.wav', 'audio/wav', 14.40, 'Good morning, everyone. Before we begin today''s lab session, please note that the spectrometer in room two-fourteen is being recalibrated. If your experiment requires it, you''ll need to book a time slot in the afternoon through the department website.', 'PROVISIONAL', TRUE);
INSERT INTO questions (code, level_id, section, part, question_type, stem, explanation, listening_audio_id, reading_passage_id, group_order, shuffle_options, content_source, active) VALUES ('L1-LA-01-Q1', (SELECT id FROM exam_levels WHERE code = 'LEVEL_1'), 'LISTENING', 'LISTENING_A', 'DETAIL', 'What should students do if they need the spectrometer?', 'La hablante dice que hay que reservar un horario por la tarde en el sitio web del departamento ("book a time slot in the afternoon").', (SELECT id FROM listening_audios WHERE code = 'L1-LA-01'), NULL, 1, TRUE, 'PROVISIONAL', TRUE);
INSERT INTO listening_audios (code, level_id, part, file_path, mime_type, duration_seconds, transcript, content_source, active) VALUES ('L1-LA-02', (SELECT id FROM exam_levels WHERE code = 'LEVEL_1'), 'LISTENING_A', 'provisional/L1-LA-02.wav', 'audio/wav', 14.56, 'The city council has approved a pilot program that converts unused parking lots into community gardens. Officials expect the gardens to reduce surface temperatures in nearby streets, although critics argue the project will make parking even harder downtown.', 'PROVISIONAL', TRUE);
INSERT INTO questions (code, level_id, section, part, question_type, stem, explanation, listening_audio_id, reading_passage_id, group_order, shuffle_options, content_source, active) VALUES ('L1-LA-02-Q1', (SELECT id FROM exam_levels WHERE code = 'LEVEL_1'), 'LISTENING', 'LISTENING_A', 'MAIN_IDEA', 'What is the announcement mainly about?', 'El tema central es el programa piloto que convierte estacionamientos sin uso en huertos comunitarios; lo demás son detalles.', (SELECT id FROM listening_audios WHERE code = 'L1-LA-02'), NULL, 1, TRUE, 'PROVISIONAL', TRUE);
INSERT INTO listening_audios (code, level_id, part, file_path, mime_type, duration_seconds, transcript, content_source, active) VALUES ('L1-LA-03', (SELECT id FROM exam_levels WHERE code = 'LEVEL_1'), 'LISTENING_A', 'provisional/L1-LA-03.wav', 'audio/wav', 14.01, 'I was planning to submit my thesis proposal this Friday, but my advisor suggested I collect another round of survey data first. Honestly, I think she''s right. The sample I have now is too small to support my conclusions.', 'PROVISIONAL', TRUE);
INSERT INTO questions (code, level_id, section, part, question_type, stem, explanation, listening_audio_id, reading_passage_id, group_order, shuffle_options, content_source, active) VALUES ('L1-LA-03-Q1', (SELECT id FROM exam_levels WHERE code = 'LEVEL_1'), 'LISTENING', 'LISTENING_A', 'INFERENCE', 'What will the speaker probably do next?', 'Ella está de acuerdo con su asesora en que la muestra es pequeña, así que lo probable es que recoja más datos antes de entregar.', (SELECT id FROM listening_audios WHERE code = 'L1-LA-03'), NULL, 1, TRUE, 'PROVISIONAL', TRUE);
INSERT INTO listening_audios (code, level_id, part, file_path, mime_type, duration_seconds, transcript, content_source, active) VALUES ('L1-LA-04', (SELECT id FROM exam_levels WHERE code = 'LEVEL_1'), 'LISTENING_A', 'provisional/L1-LA-04.wav', 'audio/wav', 13.11, 'Attention, passengers. Due to scheduled maintenance on the bridge, the express line will run on the local track between Central Station and Harbor Street until ten p.m. Expect delays of approximately fifteen minutes.', 'PROVISIONAL', TRUE);
INSERT INTO questions (code, level_id, section, part, question_type, stem, explanation, listening_audio_id, reading_passage_id, group_order, shuffle_options, content_source, active) VALUES ('L1-LA-04-Q1', (SELECT id FROM exam_levels WHERE code = 'LEVEL_1'), 'LISTENING', 'LISTENING_A', 'DETAIL', 'Why will passengers experience delays?', 'El anuncio atribuye el retraso al mantenimiento programado del puente ("scheduled maintenance on the bridge").', (SELECT id FROM listening_audios WHERE code = 'L1-LA-04'), NULL, 1, TRUE, 'PROVISIONAL', TRUE);
INSERT INTO listening_audios (code, level_id, part, file_path, mime_type, duration_seconds, transcript, content_source, active) VALUES ('L1-LB-01', (SELECT id FROM exam_levels WHERE code = 'LEVEL_1'), 'LISTENING_B', 'provisional/L1-LB-01.wav', 'audio/wav', 12.83, 'Woman: I can''t decide whether to take the statistics course this semester or wait until spring.
Man: If I were you, I''d take it now. Most of the upper-level courses list it as a prerequisite, so waiting could delay everything else.', 'PROVISIONAL', TRUE);
INSERT INTO questions (code, level_id, section, part, question_type, stem, explanation, listening_audio_id, reading_passage_id, group_order, shuffle_options, content_source, active) VALUES ('L1-LB-01-Q1', (SELECT id FROM exam_levels WHERE code = 'LEVEL_1'), 'LISTENING', 'LISTENING_B', 'SUGGESTION', 'What does the man suggest the woman do?', '"If I were you, I''d take it now" es una sugerencia de inscribirse este semestre, porque el curso es prerrequisito de otros.', (SELECT id FROM listening_audios WHERE code = 'L1-LB-01'), NULL, 1, TRUE, 'PROVISIONAL', TRUE);
INSERT INTO listening_audios (code, level_id, part, file_path, mime_type, duration_seconds, transcript, content_source, active) VALUES ('L1-LB-02', (SELECT id FROM exam_levels WHERE code = 'LEVEL_1'), 'LISTENING_B', 'provisional/L1-LB-02.wav', 'audio/wav', 10.54, 'Man: The new library hours are great. Now we can study there until midnight.
Woman: Sure, but they cut the weekend hours to make up for it. I do most of my reading on Sundays.', 'PROVISIONAL', TRUE);
INSERT INTO questions (code, level_id, section, part, question_type, stem, explanation, listening_audio_id, reading_passage_id, group_order, shuffle_options, content_source, active) VALUES ('L1-LB-02-Q1', (SELECT id FROM exam_levels WHERE code = 'LEVEL_1'), 'LISTENING', 'LISTENING_B', 'OPINION', 'What can be inferred about the woman?', 'Con "Sure, but..." matiza el comentario positivo: el recorte de fin de semana la afecta, así que no está del todo contenta.', (SELECT id FROM listening_audios WHERE code = 'L1-LB-02'), NULL, 1, TRUE, 'PROVISIONAL', TRUE);
INSERT INTO listening_audios (code, level_id, part, file_path, mime_type, duration_seconds, transcript, content_source, active) VALUES ('L1-LB-03', (SELECT id FROM exam_levels WHERE code = 'LEVEL_1'), 'LISTENING_B', 'provisional/L1-LB-03.wav', 'audio/wav', 10.14, 'Woman: Professor Lee said our lab reports can be submitted electronically from now on.
Man: Really? That''s not what I heard. I thought that only applied to the graduate sections.', 'PROVISIONAL', TRUE);
INSERT INTO questions (code, level_id, section, part, question_type, stem, explanation, listening_audio_id, reading_passage_id, group_order, shuffle_options, content_source, active) VALUES ('L1-LB-03-Q1', (SELECT id FROM exam_levels WHERE code = 'LEVEL_1'), 'LISTENING', 'LISTENING_B', 'SPEAKER_INTENTION', 'What does the man mean?', '"That''s not what I heard" expresa desacuerdo: él cree que la regla solo aplica a los grupos de posgrado.', (SELECT id FROM listening_audios WHERE code = 'L1-LB-03'), NULL, 1, TRUE, 'PROVISIONAL', TRUE);
INSERT INTO listening_audios (code, level_id, part, file_path, mime_type, duration_seconds, transcript, content_source, active) VALUES ('L1-LC-01', (SELECT id FROM exam_levels WHERE code = 'LEVEL_1'), 'LISTENING_C', 'provisional/L1-LC-01.wav', 'audio/wav', 54.38, 'Man: Hi, Dr. Morales. Do you have a minute to talk about my research project on urban heat islands?
Woman: Of course. Last time you mentioned you were having trouble with the temperature data.
Man: Right. The sensors I placed downtown recorded much higher values than the weather station, and I''m not sure whether that''s a real effect or a measurement error.
Woman: Where exactly did you install them?
Man: Mostly on metal poles near bus stops. They get direct sunlight in the afternoon.
Woman: That could explain part of it. Metal surfaces absorb heat and radiate it back. You should add radiation shields to the sensors, or move a few of them to shaded locations, and compare the readings for at least two weeks.
Man: Two weeks? My draft is due at the end of the month.
Woman: Then start tomorrow, and describe the limitation honestly in your methods section. A careful discussion of error is worth more than a dramatic result you can''t defend.', 'PROVISIONAL', TRUE);
INSERT INTO questions (code, level_id, section, part, question_type, stem, explanation, listening_audio_id, reading_passage_id, group_order, shuffle_options, content_source, active) VALUES ('L1-LC-01-Q1', (SELECT id FROM exam_levels WHERE code = 'LEVEL_1'), 'LISTENING', 'LISTENING_C', 'MAIN_IDEA', 'What is the conversation mainly about?', 'Toda la conversación gira en torno a si los datos altos de temperatura son reales o un error de medición.', (SELECT id FROM listening_audios WHERE code = 'L1-LC-01'), NULL, 1, TRUE, 'PROVISIONAL', TRUE);
INSERT INTO questions (code, level_id, section, part, question_type, stem, explanation, listening_audio_id, reading_passage_id, group_order, shuffle_options, content_source, active) VALUES ('L1-LC-01-Q2', (SELECT id FROM exam_levels WHERE code = 'LEVEL_1'), 'LISTENING', 'LISTENING_C', 'DETAIL', 'Where did the student place most of the sensors?', 'El estudiante dice "Mostly on metal poles near bus stops".', (SELECT id FROM listening_audios WHERE code = 'L1-LC-01'), NULL, 2, TRUE, 'PROVISIONAL', TRUE);
INSERT INTO questions (code, level_id, section, part, question_type, stem, explanation, listening_audio_id, reading_passage_id, group_order, shuffle_options, content_source, active) VALUES ('L1-LC-01-Q3', (SELECT id FROM exam_levels WHERE code = 'LEVEL_1'), 'LISTENING', 'LISTENING_C', 'SUGGESTION', 'What does the professor recommend?', 'La profesora sugiere poner protectores contra la radiación o mover algunos sensores a la sombra y comparar las lecturas.', (SELECT id FROM listening_audios WHERE code = 'L1-LC-01'), NULL, 3, TRUE, 'PROVISIONAL', TRUE);
INSERT INTO questions (code, level_id, section, part, question_type, stem, explanation, listening_audio_id, reading_passage_id, group_order, shuffle_options, content_source, active) VALUES ('L1-LC-01-Q4', (SELECT id FROM exam_levels WHERE code = 'LEVEL_1'), 'LISTENING', 'LISTENING_C', 'INFERENCE', 'What does the professor imply about the student''s report?', '"A careful discussion of error is worth more than a dramatic result" implica que importa más reconocer las limitaciones.', (SELECT id FROM listening_audios WHERE code = 'L1-LC-01'), NULL, 4, TRUE, 'PROVISIONAL', TRUE);
INSERT INTO listening_audios (code, level_id, part, file_path, mime_type, duration_seconds, transcript, content_source, active) VALUES ('L1-LC-02', (SELECT id FROM exam_levels WHERE code = 'LEVEL_1'), 'LISTENING_C', 'provisional/L1-LC-02.wav', 'audio/wav', 45.76, 'Woman: Excuse me, is this the career services office? I''d like some advice about summer internships.
Man: You''re in the right place. What field are you interested in?
Woman: Environmental engineering. I''ve applied to three companies, but I haven''t heard back from any of them.
Man: When did you send the applications?
Woman: About a month ago. I used the same cover letter for all three.
Man: That might be the issue. Recruiters can usually tell when a letter is generic. Try mentioning a specific project each company has worked on and explain how your coursework connects to it.
Woman: That makes sense. Should I contact the companies again?
Man: A short, polite follow-up email is fine. And come to our workshop on Thursday. We''ll review resumes one on one.', 'PROVISIONAL', TRUE);
INSERT INTO questions (code, level_id, section, part, question_type, stem, explanation, listening_audio_id, reading_passage_id, group_order, shuffle_options, content_source, active) VALUES ('L1-LC-02-Q1', (SELECT id FROM exam_levels WHERE code = 'LEVEL_1'), 'LISTENING', 'LISTENING_C', 'DETAIL', 'Why does the student visit the office?', 'Ella dice al inicio que quiere consejo sobre prácticas de verano ("advice about summer internships").', (SELECT id FROM listening_audios WHERE code = 'L1-LC-02'), NULL, 1, TRUE, 'PROVISIONAL', TRUE);
INSERT INTO questions (code, level_id, section, part, question_type, stem, explanation, listening_audio_id, reading_passage_id, group_order, shuffle_options, content_source, active) VALUES ('L1-LC-02-Q2', (SELECT id FROM exam_levels WHERE code = 'LEVEL_1'), 'LISTENING', 'LISTENING_C', 'INFERENCE', 'What does the advisor think may be the problem?', 'Él señala que usar la misma carta para todas las empresas la hace parecer genérica.', (SELECT id FROM listening_audios WHERE code = 'L1-LC-02'), NULL, 2, TRUE, 'PROVISIONAL', TRUE);
INSERT INTO questions (code, level_id, section, part, question_type, stem, explanation, listening_audio_id, reading_passage_id, group_order, shuffle_options, content_source, active) VALUES ('L1-LC-02-Q3', (SELECT id FROM exam_levels WHERE code = 'LEVEL_1'), 'LISTENING', 'LISTENING_C', 'SUGGESTION', 'What does the advisor say about contacting the companies again?', 'Dice "A short, polite follow-up email is fine".', (SELECT id FROM listening_audios WHERE code = 'L1-LC-02'), NULL, 3, TRUE, 'PROVISIONAL', TRUE);
INSERT INTO questions (code, level_id, section, part, question_type, stem, explanation, listening_audio_id, reading_passage_id, group_order, shuffle_options, content_source, active) VALUES ('L1-LC-02-Q4', (SELECT id FROM exam_levels WHERE code = 'LEVEL_1'), 'LISTENING', 'LISTENING_C', 'DETAIL', 'What will happen at the workshop on Thursday?', '"We''ll review resumes one on one": revisarán currículums de forma individual.', (SELECT id FROM listening_audios WHERE code = 'L1-LC-02'), NULL, 4, TRUE, 'PROVISIONAL', TRUE);
INSERT INTO listening_audios (code, level_id, part, file_path, mime_type, duration_seconds, transcript, content_source, active) VALUES ('L2-LA-01', (SELECT id FROM exam_levels WHERE code = 'LEVEL_2'), 'LISTENING_A', 'provisional/L2-LA-01.wav', 'audio/wav', 9.58, 'Hi, this is a message for Daniel. Your new glasses are ready. You can pick them up any day this week before six o''clock. Please bring your receipt.', 'PROVISIONAL', TRUE);
INSERT INTO questions (code, level_id, section, part, question_type, stem, explanation, listening_audio_id, reading_passage_id, group_order, shuffle_options, content_source, active) VALUES ('L2-LA-01-Q1', (SELECT id FROM exam_levels WHERE code = 'LEVEL_2'), 'LISTENING', 'LISTENING_A', 'DETAIL', 'What does Daniel need to bring?', 'El mensaje termina con "Please bring your receipt".', (SELECT id FROM listening_audios WHERE code = 'L2-LA-01'), NULL, 1, TRUE, 'PROVISIONAL', TRUE);
INSERT INTO listening_audios (code, level_id, part, file_path, mime_type, duration_seconds, transcript, content_source, active) VALUES ('L2-LA-02', (SELECT id FROM exam_levels WHERE code = 'LEVEL_2'), 'LISTENING_A', 'provisional/L2-LA-02.wav', 'audio/wav', 8.09, 'Welcome to Green Market. Today, all fruit and vegetables are twenty percent off. The offer ends at three p.m., so don''t miss it.', 'PROVISIONAL', TRUE);
INSERT INTO questions (code, level_id, section, part, question_type, stem, explanation, listening_audio_id, reading_passage_id, group_order, shuffle_options, content_source, active) VALUES ('L2-LA-02-Q1', (SELECT id FROM exam_levels WHERE code = 'LEVEL_2'), 'LISTENING', 'LISTENING_A', 'DETAIL', 'When does the offer end?', 'El anuncio dice "The offer ends at three p.m.".', (SELECT id FROM listening_audios WHERE code = 'L2-LA-02'), NULL, 1, TRUE, 'PROVISIONAL', TRUE);
INSERT INTO listening_audios (code, level_id, part, file_path, mime_type, duration_seconds, transcript, content_source, active) VALUES ('L2-LA-03', (SELECT id FROM exam_levels WHERE code = 'LEVEL_2'), 'LISTENING_A', 'provisional/L2-LA-03.wav', 'audio/wav', 7.75, 'I usually ride my bike to work, but it''s raining a lot today, so I''m going to take the bus. I hope it isn''t too crowded.', 'PROVISIONAL', TRUE);
INSERT INTO questions (code, level_id, section, part, question_type, stem, explanation, listening_audio_id, reading_passage_id, group_order, shuffle_options, content_source, active) VALUES ('L2-LA-03-Q1', (SELECT id FROM exam_levels WHERE code = 'LEVEL_2'), 'LISTENING', 'LISTENING_A', 'DETAIL', 'Why is the woman taking the bus today?', 'Ella explica que hoy llueve mucho ("it''s raining a lot today").', (SELECT id FROM listening_audios WHERE code = 'L2-LA-03'), NULL, 1, TRUE, 'PROVISIONAL', TRUE);
INSERT INTO listening_audios (code, level_id, part, file_path, mime_type, duration_seconds, transcript, content_source, active) VALUES ('L2-LB-01', (SELECT id FROM exam_levels WHERE code = 'LEVEL_2'), 'LISTENING_B', 'provisional/L2-LB-01.wav', 'audio/wav', 8.35, 'Man: I''m so hungry. Do you want to get a pizza?
Woman: We had pizza yesterday. How about that new Mexican place on the corner?', 'PROVISIONAL', TRUE);
INSERT INTO questions (code, level_id, section, part, question_type, stem, explanation, listening_audio_id, reading_passage_id, group_order, shuffle_options, content_source, active) VALUES ('L2-LB-01-Q1', (SELECT id FROM exam_levels WHERE code = 'LEVEL_2'), 'LISTENING', 'LISTENING_B', 'SUGGESTION', 'What does the woman suggest?', '"How about that new Mexican place?" es una sugerencia de ir al restaurante mexicano.', (SELECT id FROM listening_audios WHERE code = 'L2-LB-01'), NULL, 1, TRUE, 'PROVISIONAL', TRUE);
INSERT INTO listening_audios (code, level_id, part, file_path, mime_type, duration_seconds, transcript, content_source, active) VALUES ('L2-LB-02', (SELECT id FROM exam_levels WHERE code = 'LEVEL_2'), 'LISTENING_B', 'provisional/L2-LB-02.wav', 'audio/wav', 7.47, 'Woman: Did you like the movie last night?
Man: The actors were good, but it was way too long. I almost fell asleep.', 'PROVISIONAL', TRUE);
INSERT INTO questions (code, level_id, section, part, question_type, stem, explanation, listening_audio_id, reading_passage_id, group_order, shuffle_options, content_source, active) VALUES ('L2-LB-02-Q1', (SELECT id FROM exam_levels WHERE code = 'LEVEL_2'), 'LISTENING', 'LISTENING_B', 'OPINION', 'What is the man''s opinion of the movie?', 'Reconoce que los actores eran buenos, pero dice que era demasiado larga ("way too long").', (SELECT id FROM listening_audios WHERE code = 'L2-LB-02'), NULL, 1, TRUE, 'PROVISIONAL', TRUE);
INSERT INTO listening_audios (code, level_id, part, file_path, mime_type, duration_seconds, transcript, content_source, active) VALUES ('L2-LC-01', (SELECT id FROM exam_levels WHERE code = 'LEVEL_2'), 'LISTENING_C', 'provisional/L2-LC-01.wav', 'audio/wav', 34.29, 'Woman: Hi, Mark. Are you ready for the trip to the mountains on Saturday?
Man: Almost. I bought new boots, but I still need a warm jacket. The weather report says it will be very cold at night.
Woman: You can borrow my brother''s jacket. He isn''t coming this time.
Man: Thanks, that''s great. What time are we leaving?
Woman: At six in the morning. We want to arrive before lunch, so please don''t be late.
Man: Six? That''s early. Okay, I''ll go to bed early on Friday.
Woman: Good idea. And bring some snacks. There are no stores near the cabin.', 'PROVISIONAL', TRUE);
INSERT INTO questions (code, level_id, section, part, question_type, stem, explanation, listening_audio_id, reading_passage_id, group_order, shuffle_options, content_source, active) VALUES ('L2-LC-01-Q1', (SELECT id FROM exam_levels WHERE code = 'LEVEL_2'), 'LISTENING', 'LISTENING_C', 'MAIN_IDEA', 'What are the speakers mainly talking about?', 'Hablan de los preparativos del viaje a las montañas del sábado.', (SELECT id FROM listening_audios WHERE code = 'L2-LC-01'), NULL, 1, TRUE, 'PROVISIONAL', TRUE);
INSERT INTO questions (code, level_id, section, part, question_type, stem, explanation, listening_audio_id, reading_passage_id, group_order, shuffle_options, content_source, active) VALUES ('L2-LC-01-Q2', (SELECT id FROM exam_levels WHERE code = 'LEVEL_2'), 'LISTENING', 'LISTENING_C', 'DETAIL', 'What does Mark still need?', 'Mark dice que ya compró botas, pero aún necesita una chamarra abrigadora ("a warm jacket").', (SELECT id FROM listening_audios WHERE code = 'L2-LC-01'), NULL, 2, TRUE, 'PROVISIONAL', TRUE);
INSERT INTO questions (code, level_id, section, part, question_type, stem, explanation, listening_audio_id, reading_passage_id, group_order, shuffle_options, content_source, active) VALUES ('L2-LC-01-Q3', (SELECT id FROM exam_levels WHERE code = 'LEVEL_2'), 'LISTENING', 'LISTENING_C', 'DETAIL', 'What time will they leave?', 'Ella responde "At six in the morning".', (SELECT id FROM listening_audios WHERE code = 'L2-LC-01'), NULL, 3, TRUE, 'PROVISIONAL', TRUE);
INSERT INTO questions (code, level_id, section, part, question_type, stem, explanation, listening_audio_id, reading_passage_id, group_order, shuffle_options, content_source, active) VALUES ('L2-LC-01-Q4', (SELECT id FROM exam_levels WHERE code = 'LEVEL_2'), 'LISTENING', 'LISTENING_C', 'INFERENCE', 'Why should Mark bring snacks?', 'Ella explica que no hay tiendas cerca de la cabaña.', (SELECT id FROM listening_audios WHERE code = 'L2-LC-01'), NULL, 4, TRUE, 'PROVISIONAL', TRUE);

-- Grammar
INSERT INTO questions (code, level_id, section, part, question_type, stem, explanation, listening_audio_id, reading_passage_id, group_order, shuffle_options, content_source, active) VALUES ('L1-SC-01', (SELECT id FROM exam_levels WHERE code = 'LEVEL_1'), 'GRAMMAR', 'SENTENCE_COMPLETION', 'SENTENCE_COMPLETION', 'Had the committee reviewed the data more carefully, it _____ the error before publication.', 'Condicional tipo 3 con inversión: "Had + participio" pide "would have + participio" en la otra cláusula.', NULL, NULL, 1, TRUE, 'PROVISIONAL', TRUE);
INSERT INTO questions (code, level_id, section, part, question_type, stem, explanation, listening_audio_id, reading_passage_id, group_order, shuffle_options, content_source, active) VALUES ('L1-SC-02', (SELECT id FROM exam_levels WHERE code = 'LEVEL_1'), 'GRAMMAR', 'SENTENCE_COMPLETION', 'SENTENCE_COMPLETION', 'The researchers insisted that every participant _____ the consent form before the session.', 'Después de verbos como "insist that" se usa el subjuntivo: el verbo en forma base ("sign").', NULL, NULL, 1, TRUE, 'PROVISIONAL', TRUE);
INSERT INTO questions (code, level_id, section, part, question_type, stem, explanation, listening_audio_id, reading_passage_id, group_order, shuffle_options, content_source, active) VALUES ('L1-SC-03', (SELECT id FROM exam_levels WHERE code = 'LEVEL_1'), 'GRAMMAR', 'SENTENCE_COMPLETION', 'SENTENCE_COMPLETION', 'Not only _____ the deadline, but they also exceeded the budget.', '"Not only" al inicio provoca inversión con auxiliar: "did they miss".', NULL, NULL, 1, TRUE, 'PROVISIONAL', TRUE);
INSERT INTO questions (code, level_id, section, part, question_type, stem, explanation, listening_audio_id, reading_passage_id, group_order, shuffle_options, content_source, active) VALUES ('L1-SC-04', (SELECT id FROM exam_levels WHERE code = 'LEVEL_1'), 'GRAMMAR', 'SENTENCE_COMPLETION', 'SENTENCE_COMPLETION', 'The theory, _____ was first proposed in 1915, is still debated today.', 'En una cláusula relativa no restrictiva (entre comas) sobre una cosa se usa "which", no "that".', NULL, NULL, 1, TRUE, 'PROVISIONAL', TRUE);
INSERT INTO questions (code, level_id, section, part, question_type, stem, explanation, listening_audio_id, reading_passage_id, group_order, shuffle_options, content_source, active) VALUES ('L1-SC-05', (SELECT id FROM exam_levels WHERE code = 'LEVEL_1'), 'GRAMMAR', 'SENTENCE_COMPLETION', 'SENTENCE_COMPLETION', 'By the time the results are published, the team _____ on the project for five years.', 'Una duración que llegará hasta un momento futuro usa el futuro perfecto continuo.', NULL, NULL, 1, TRUE, 'PROVISIONAL', TRUE);
INSERT INTO questions (code, level_id, section, part, question_type, stem, explanation, listening_audio_id, reading_passage_id, group_order, shuffle_options, content_source, active) VALUES ('L1-SC-06', (SELECT id FROM exam_levels WHERE code = 'LEVEL_1'), 'GRAMMAR', 'SENTENCE_COMPLETION', 'SENTENCE_COMPLETION', '_____ the limited funding, the laboratory produced remarkable results.', '"Despite" va seguido de un sustantivo ("the limited funding"); "although" necesitaría una oración completa.', NULL, NULL, 1, TRUE, 'PROVISIONAL', TRUE);
INSERT INTO questions (code, level_id, section, part, question_type, stem, explanation, listening_audio_id, reading_passage_id, group_order, shuffle_options, content_source, active) VALUES ('L1-SC-07', (SELECT id FROM exam_levels WHERE code = 'LEVEL_1'), 'GRAMMAR', 'SENTENCE_COMPLETION', 'SENTENCE_COMPLETION', 'The samples need _____ at a constant temperature.', 'Las muestras no se almacenan a sí mismas: se requiere el infinitivo pasivo "to be stored".', NULL, NULL, 1, TRUE, 'PROVISIONAL', TRUE);
INSERT INTO questions (code, level_id, section, part, question_type, stem, explanation, listening_audio_id, reading_passage_id, group_order, shuffle_options, content_source, active) VALUES ('L1-SC-08', (SELECT id FROM exam_levels WHERE code = 'LEVEL_1'), 'GRAMMAR', 'SENTENCE_COMPLETION', 'SENTENCE_COMPLETION', 'Rarely _____ such a significant discovery in this field.', 'Adverbios negativos como "rarely" al inicio provocan inversión sujeto-auxiliar.', NULL, NULL, 1, TRUE, 'PROVISIONAL', TRUE);
INSERT INTO questions (code, level_id, section, part, question_type, stem, explanation, listening_audio_id, reading_passage_id, group_order, shuffle_options, content_source, active) VALUES ('L1-EI-01', (SELECT id FROM exam_levels WHERE code = 'LEVEL_1'), 'GRAMMAR', 'ERROR_IDENTIFICATION', 'ERROR_IDENTIFICATION', 'The number of students who has enrolled in online courses increased sharply last year.', '"who" se refiere a "students" (plural), así que debe ser "who have enrolled".', NULL, NULL, 1, FALSE, 'PROVISIONAL', TRUE);
INSERT INTO questions (code, level_id, section, part, question_type, stem, explanation, listening_audio_id, reading_passage_id, group_order, shuffle_options, content_source, active) VALUES ('L1-EI-02', (SELECT id FROM exam_levels WHERE code = 'LEVEL_1'), 'GRAMMAR', 'ERROR_IDENTIFICATION', 'ERROR_IDENTIFICATION', 'Neither the manager nor the employees was informed about the changes in the policy.', 'Con "neither... nor" el verbo concuerda con el sujeto más cercano ("employees"): "were informed".', NULL, NULL, 1, FALSE, 'PROVISIONAL', TRUE);
INSERT INTO questions (code, level_id, section, part, question_type, stem, explanation, listening_audio_id, reading_passage_id, group_order, shuffle_options, content_source, active) VALUES ('L1-EI-03', (SELECT id FROM exam_levels WHERE code = 'LEVEL_1'), 'GRAMMAR', 'ERROR_IDENTIFICATION', 'ERROR_IDENTIFICATION', 'Each of the proposals were carefully evaluated by an independent panel of experts.', 'El sujeto es "each" (singular): "was carefully evaluated".', NULL, NULL, 1, FALSE, 'PROVISIONAL', TRUE);
INSERT INTO questions (code, level_id, section, part, question_type, stem, explanation, listening_audio_id, reading_passage_id, group_order, shuffle_options, content_source, active) VALUES ('L1-EI-04', (SELECT id FROM exam_levels WHERE code = 'LEVEL_1'), 'GRAMMAR', 'ERROR_IDENTIFICATION', 'ERROR_IDENTIFICATION', 'Having finished the experiment, the results were sent to the journal for review.', 'Modificador mal colocado: los resultados no terminaron el experimento. Debe aparecer quién lo hizo ("the team sent the results").', NULL, NULL, 1, FALSE, 'PROVISIONAL', TRUE);
INSERT INTO questions (code, level_id, section, part, question_type, stem, explanation, listening_audio_id, reading_passage_id, group_order, shuffle_options, content_source, active) VALUES ('L1-EI-05', (SELECT id FROM exam_levels WHERE code = 'LEVEL_1'), 'GRAMMAR', 'ERROR_IDENTIFICATION', 'ERROR_IDENTIFICATION', 'The professor suggested that we should to revise the introduction before submitting it.', 'Después de un modal no va "to": "should revise".', NULL, NULL, 1, FALSE, 'PROVISIONAL', TRUE);
INSERT INTO questions (code, level_id, section, part, question_type, stem, explanation, listening_audio_id, reading_passage_id, group_order, shuffle_options, content_source, active) VALUES ('L1-EI-06', (SELECT id FROM exam_levels WHERE code = 'LEVEL_1'), 'GRAMMAR', 'ERROR_IDENTIFICATION', 'ERROR_IDENTIFICATION', 'Despite of the heavy rain, the field researchers continued collecting samples.', '"Despite" no lleva "of". Se dice "despite the heavy rain" o "in spite of the heavy rain".', NULL, NULL, 1, FALSE, 'PROVISIONAL', TRUE);
INSERT INTO questions (code, level_id, section, part, question_type, stem, explanation, listening_audio_id, reading_passage_id, group_order, shuffle_options, content_source, active) VALUES ('L2-SC-01', (SELECT id FROM exam_levels WHERE code = 'LEVEL_2'), 'GRAMMAR', 'SENTENCE_COMPLETION', 'SENTENCE_COMPLETION', 'She _____ to the university every day.', 'Presente simple con tercera persona del singular: "she goes".', NULL, NULL, 1, TRUE, 'PROVISIONAL', TRUE);
INSERT INTO questions (code, level_id, section, part, question_type, stem, explanation, listening_audio_id, reading_passage_id, group_order, shuffle_options, content_source, active) VALUES ('L2-SC-02', (SELECT id FROM exam_levels WHERE code = 'LEVEL_2'), 'GRAMMAR', 'SENTENCE_COMPLETION', 'SENTENCE_COMPLETION', 'We _____ dinner when the phone rang.', 'Una acción en progreso interrumpida por otra en pasado usa el pasado continuo.', NULL, NULL, 1, TRUE, 'PROVISIONAL', TRUE);
INSERT INTO questions (code, level_id, section, part, question_type, stem, explanation, listening_audio_id, reading_passage_id, group_order, shuffle_options, content_source, active) VALUES ('L2-SC-03', (SELECT id FROM exam_levels WHERE code = 'LEVEL_2'), 'GRAMMAR', 'SENTENCE_COMPLETION', 'SENTENCE_COMPLETION', 'This bag is _____ than the blue one.', 'Comparativo de un adjetivo corto terminado en -y: "heavier".', NULL, NULL, 1, TRUE, 'PROVISIONAL', TRUE);
INSERT INTO questions (code, level_id, section, part, question_type, stem, explanation, listening_audio_id, reading_passage_id, group_order, shuffle_options, content_source, active) VALUES ('L2-SC-04', (SELECT id FROM exam_levels WHERE code = 'LEVEL_2'), 'GRAMMAR', 'SENTENCE_COMPLETION', 'SENTENCE_COMPLETION', 'I have lived in this city _____ 2019.', 'Con un punto de inicio (un año) se usa "since"; "for" se usa con duraciones.', NULL, NULL, 1, TRUE, 'PROVISIONAL', TRUE);
INSERT INTO questions (code, level_id, section, part, question_type, stem, explanation, listening_audio_id, reading_passage_id, group_order, shuffle_options, content_source, active) VALUES ('L2-SC-05', (SELECT id FROM exam_levels WHERE code = 'LEVEL_2'), 'GRAMMAR', 'SENTENCE_COMPLETION', 'SENTENCE_COMPLETION', 'If it _____ tomorrow, we will stay at home.', 'Condicional tipo 1: "if" + presente simple, y "will" en la otra cláusula.', NULL, NULL, 1, TRUE, 'PROVISIONAL', TRUE);
INSERT INTO questions (code, level_id, section, part, question_type, stem, explanation, listening_audio_id, reading_passage_id, group_order, shuffle_options, content_source, active) VALUES ('L2-SC-06', (SELECT id FROM exam_levels WHERE code = 'LEVEL_2'), 'GRAMMAR', 'SENTENCE_COMPLETION', 'SENTENCE_COMPLETION', 'There isn''t _____ milk in the fridge.', 'En oraciones negativas con sustantivos incontables se usa "any".', NULL, NULL, 1, TRUE, 'PROVISIONAL', TRUE);
INSERT INTO questions (code, level_id, section, part, question_type, stem, explanation, listening_audio_id, reading_passage_id, group_order, shuffle_options, content_source, active) VALUES ('L2-EI-01', (SELECT id FROM exam_levels WHERE code = 'LEVEL_2'), 'GRAMMAR', 'ERROR_IDENTIFICATION', 'ERROR_IDENTIFICATION', 'My brother don''t like to wake up early on weekends.', 'Con tercera persona del singular se usa "doesn''t": "My brother doesn''t like".', NULL, NULL, 1, FALSE, 'PROVISIONAL', TRUE);
INSERT INTO questions (code, level_id, section, part, question_type, stem, explanation, listening_audio_id, reading_passage_id, group_order, shuffle_options, content_source, active) VALUES ('L2-EI-02', (SELECT id FROM exam_levels WHERE code = 'LEVEL_2'), 'GRAMMAR', 'ERROR_IDENTIFICATION', 'ERROR_IDENTIFICATION', 'Yesterday I go to the supermarket with my mother.', '"Yesterday" pide pasado simple: "I went".', NULL, NULL, 1, FALSE, 'PROVISIONAL', TRUE);
INSERT INTO questions (code, level_id, section, part, question_type, stem, explanation, listening_audio_id, reading_passage_id, group_order, shuffle_options, content_source, active) VALUES ('L2-EI-03', (SELECT id FROM exam_levels WHERE code = 'LEVEL_2'), 'GRAMMAR', 'ERROR_IDENTIFICATION', 'ERROR_IDENTIFICATION', 'There are many informations about the course on the website.', '"Information" es incontable: "a lot of information" (y "There is").', NULL, NULL, 1, FALSE, 'PROVISIONAL', TRUE);
INSERT INTO questions (code, level_id, section, part, question_type, stem, explanation, listening_audio_id, reading_passage_id, group_order, shuffle_options, content_source, active) VALUES ('L2-EI-04', (SELECT id FROM exam_levels WHERE code = 'LEVEL_2'), 'GRAMMAR', 'ERROR_IDENTIFICATION', 'ERROR_IDENTIFICATION', 'She is more taller than her older sister.', '"Taller" ya es comparativo; no se combina con "more".', NULL, NULL, 1, FALSE, 'PROVISIONAL', TRUE);

-- Reading
INSERT INTO reading_passages (code, level_id, title, content, content_source, active) VALUES ('L1-RP-01', (SELECT id FROM exam_levels WHERE code = 'LEVEL_1'), 'Bioluminescence in the Deep Ocean', 'Below a depth of about one thousand meters, sunlight no longer penetrates the ocean, yet the darkness is far from complete. An estimated three quarters of the animals living there are capable of bioluminescence, the production of light through a chemical reaction inside their bodies. In most cases, an enzyme called luciferase acts on a molecule known as luciferin, releasing energy in the form of visible light.

Scientists have identified several functions for this ability. Some predators, such as the anglerfish, use a glowing lure to attract prey close enough to be captured. Other species rely on light for defense: certain shrimp release a bright cloud that confuses attackers, giving the shrimp time to escape. Perhaps the most subtle strategy is counter-illumination. Animals that swim in the dim upper layers produce light on their undersides that matches the faint glow from above, which makes their silhouettes nearly invisible to predators looking up.

Researchers studying these organisms face considerable obstacles. Many deep-sea species are damaged by the changes in pressure and temperature when they are brought to the surface, so their behavior must be observed with remotely operated vehicles. Even then, the vehicles'' own lights can disturb the animals. For this reason, some teams now use cameras sensitive enough to record bioluminescence without any additional illumination.

The study of bioluminescence has also produced practical benefits. Proteins derived from luminous organisms are widely used in medical research to track how cells grow and how diseases spread, demonstrating that discoveries in remote environments can have unexpected applications.', 'PROVISIONAL', TRUE);
INSERT INTO questions (code, level_id, section, part, question_type, stem, explanation, listening_audio_id, reading_passage_id, group_order, shuffle_options, content_source, active) VALUES ('L1-RP-01-Q1', (SELECT id FROM exam_levels WHERE code = 'LEVEL_1'), 'READING', 'READING_PASSAGE', 'MAIN_IDEA', 'What is the passage mainly about?', 'El texto explica qué es la bioluminiscencia, sus funciones, cómo se estudia y sus aplicaciones; las demás opciones son detalles.', NULL, (SELECT id FROM reading_passages WHERE code = 'L1-RP-01'), 1, TRUE, 'PROVISIONAL', TRUE);
INSERT INTO questions (code, level_id, section, part, question_type, stem, explanation, listening_audio_id, reading_passage_id, group_order, shuffle_options, content_source, active) VALUES ('L1-RP-01-Q2', (SELECT id FROM exam_levels WHERE code = 'LEVEL_1'), 'READING', 'READING_PASSAGE', 'SUPPORTING_DETAIL', 'According to the passage, how do certain shrimp use light?', 'El segundo párrafo dice que ciertos camarones liberan una nube brillante que confunde a los atacantes.', NULL, (SELECT id FROM reading_passages WHERE code = 'L1-RP-01'), 2, TRUE, 'PROVISIONAL', TRUE);
INSERT INTO questions (code, level_id, section, part, question_type, stem, explanation, listening_audio_id, reading_passage_id, group_order, shuffle_options, content_source, active) VALUES ('L1-RP-01-Q3', (SELECT id FROM exam_levels WHERE code = 'LEVEL_1'), 'READING', 'READING_PASSAGE', 'VOCABULARY_IN_CONTEXT', 'The word "subtle" in paragraph 2 is closest in meaning to', 'La contrailuminación funciona porque es difícil de notar; "subtle" significa sutil, poco evidente.', NULL, (SELECT id FROM reading_passages WHERE code = 'L1-RP-01'), 3, TRUE, 'PROVISIONAL', TRUE);
INSERT INTO questions (code, level_id, section, part, question_type, stem, explanation, listening_audio_id, reading_passage_id, group_order, shuffle_options, content_source, active) VALUES ('L1-RP-01-Q4', (SELECT id FROM exam_levels WHERE code = 'LEVEL_1'), 'READING', 'READING_PASSAGE', 'INFERENCE', 'What can be inferred about counter-illumination?', 'Sirve para ocultar la silueta ante depredadores que miran hacia arriba, es decir, ante quienes observan desde abajo.', NULL, (SELECT id FROM reading_passages WHERE code = 'L1-RP-01'), 4, TRUE, 'PROVISIONAL', TRUE);
INSERT INTO questions (code, level_id, section, part, question_type, stem, explanation, listening_audio_id, reading_passage_id, group_order, shuffle_options, content_source, active) VALUES ('L1-RP-01-Q5', (SELECT id FROM exam_levels WHERE code = 'LEVEL_1'), 'READING', 'READING_PASSAGE', 'AUTHOR_PURPOSE', 'Why does the author mention medical research in the last paragraph?', 'El último párrafo presenta beneficios prácticos inesperados de estas investigaciones.', NULL, (SELECT id FROM reading_passages WHERE code = 'L1-RP-01'), 5, TRUE, 'PROVISIONAL', TRUE);
INSERT INTO reading_passages (code, level_id, title, content, content_source, active) VALUES ('L1-RP-02', (SELECT id FROM exam_levels WHERE code = 'LEVEL_1'), 'The Psychology of Habit Formation', 'Psychologists define a habit as a behavior that is triggered automatically by a specific context, with little conscious decision-making. Although people often believe that habits are formed in a fixed period, such as twenty-one days, research suggests the process is far more variable. In one well-known study, participants needed anywhere from eighteen to more than two hundred days before a new behavior, like drinking water after breakfast, became automatic.

The formation of a habit depends largely on repetition in a stable context. When the same action is performed repeatedly in the same situation, the brain gradually associates the cue with the response. Over time, control of the behavior shifts from regions involved in deliberate planning to those that support automatic routines. This shift explains why habits can persist even when a person no longer values the original goal.

Because habits rely on context, changes in environment can be a powerful tool. People who move to a new city or start a new job often find it easier to adopt healthier routines, since the cues that triggered their old behaviors are no longer present. Some researchers call this the "habit discontinuity" effect. It suggests that interventions designed to change behavior may be more successful if they are timed to coincide with major life transitions.

Critics caution, however, that focusing only on habits may overlook the role of motivation and social influence. A person surrounded by others who exercise regularly, for instance, may adopt that behavior faster than someone who relies solely on repetition. Most experts therefore recommend combining stable cues with social support.', 'PROVISIONAL', TRUE);
INSERT INTO questions (code, level_id, section, part, question_type, stem, explanation, listening_audio_id, reading_passage_id, group_order, shuffle_options, content_source, active) VALUES ('L1-RP-02-Q1', (SELECT id FROM exam_levels WHERE code = 'LEVEL_1'), 'READING', 'READING_PASSAGE', 'SUPPORTING_DETAIL', 'According to the passage, how long does it take to form a habit?', 'El estudio citado encontró entre 18 y más de 200 días: el proceso es muy variable.', NULL, (SELECT id FROM reading_passages WHERE code = 'L1-RP-02'), 1, TRUE, 'PROVISIONAL', TRUE);
INSERT INTO questions (code, level_id, section, part, question_type, stem, explanation, listening_audio_id, reading_passage_id, group_order, shuffle_options, content_source, active) VALUES ('L1-RP-02-Q2', (SELECT id FROM exam_levels WHERE code = 'LEVEL_1'), 'READING', 'READING_PASSAGE', 'REFERENCE', 'The word "those" in paragraph 2 refers to', '"those that support automatic routines" retoma "regions": regiones del cerebro.', NULL, (SELECT id FROM reading_passages WHERE code = 'L1-RP-02'), 2, TRUE, 'PROVISIONAL', TRUE);
INSERT INTO questions (code, level_id, section, part, question_type, stem, explanation, listening_audio_id, reading_passage_id, group_order, shuffle_options, content_source, active) VALUES ('L1-RP-02-Q3', (SELECT id FROM exam_levels WHERE code = 'LEVEL_1'), 'READING', 'READING_PASSAGE', 'INFERENCE', 'What can be inferred about people who move to a new city?', 'Al desaparecer las señales que activaban los hábitos antiguos, adoptar rutinas nuevas resulta más fácil.', NULL, (SELECT id FROM reading_passages WHERE code = 'L1-RP-02'), 3, TRUE, 'PROVISIONAL', TRUE);
INSERT INTO questions (code, level_id, section, part, question_type, stem, explanation, listening_audio_id, reading_passage_id, group_order, shuffle_options, content_source, active) VALUES ('L1-RP-02-Q4', (SELECT id FROM exam_levels WHERE code = 'LEVEL_1'), 'READING', 'READING_PASSAGE', 'VOCABULARY_IN_CONTEXT', 'The word "coincide" in paragraph 3 is closest in meaning to', 'Programar las intervenciones para que "coincidan" con transiciones de vida significa que ocurran al mismo tiempo.', NULL, (SELECT id FROM reading_passages WHERE code = 'L1-RP-02'), 4, TRUE, 'PROVISIONAL', TRUE);
INSERT INTO questions (code, level_id, section, part, question_type, stem, explanation, listening_audio_id, reading_passage_id, group_order, shuffle_options, content_source, active) VALUES ('L1-RP-02-Q5', (SELECT id FROM exam_levels WHERE code = 'LEVEL_1'), 'READING', 'READING_PASSAGE', 'AUTHOR_PURPOSE', 'Why does the author mention critics in the last paragraph?', 'Los críticos señalan que centrarse solo en hábitos deja de lado la motivación y la influencia social.', NULL, (SELECT id FROM reading_passages WHERE code = 'L1-RP-02'), 5, TRUE, 'PROVISIONAL', TRUE);
INSERT INTO reading_passages (code, level_id, title, content, content_source, active) VALUES ('L2-RP-01', (SELECT id FROM exam_levels WHERE code = 'LEVEL_2'), 'A New Community Library', 'Last spring, the small town of Riverside opened a new community library. Before that, people had to drive forty minutes to the nearest library in the city. Many families did not have time to make the trip, so children often read the same few books again and again.

The new library is in an old train station that was empty for many years. Volunteers painted the walls, built shelves, and collected more than five thousand books from donations. The building still has the original station clock, which has become a popular place for photos.

The library is open six days a week. In addition to lending books, it offers free computer classes for older adults and a reading hour for children every Saturday morning. Students also use the quiet study room after school, especially before exams.

The librarian, Ms. Ortega, says the project has changed the town. "People come here to read, but they also come to meet their neighbors," she explains. Next year, the town hopes to add a small garden behind the building where visitors can read outside.', 'PROVISIONAL', TRUE);
INSERT INTO questions (code, level_id, section, part, question_type, stem, explanation, listening_audio_id, reading_passage_id, group_order, shuffle_options, content_source, active) VALUES ('L2-RP-01-Q1', (SELECT id FROM exam_levels WHERE code = 'LEVEL_2'), 'READING', 'READING_PASSAGE', 'MAIN_IDEA', 'What is the passage mainly about?', 'El texto describe la nueva biblioteca de Riverside y lo que ofrece a la comunidad.', NULL, (SELECT id FROM reading_passages WHERE code = 'L2-RP-01'), 1, TRUE, 'PROVISIONAL', TRUE);
INSERT INTO questions (code, level_id, section, part, question_type, stem, explanation, listening_audio_id, reading_passage_id, group_order, shuffle_options, content_source, active) VALUES ('L2-RP-01-Q2', (SELECT id FROM exam_levels WHERE code = 'LEVEL_2'), 'READING', 'READING_PASSAGE', 'SUPPORTING_DETAIL', 'Where is the new library?', 'El segundo párrafo dice que está en una antigua estación de tren.', NULL, (SELECT id FROM reading_passages WHERE code = 'L2-RP-01'), 2, TRUE, 'PROVISIONAL', TRUE);
INSERT INTO questions (code, level_id, section, part, question_type, stem, explanation, listening_audio_id, reading_passage_id, group_order, shuffle_options, content_source, active) VALUES ('L2-RP-01-Q3', (SELECT id FROM exam_levels WHERE code = 'LEVEL_2'), 'READING', 'READING_PASSAGE', 'REFERENCE', 'The word "which" in paragraph 2 refers to', 'Lo que se volvió un lugar popular para fotos es el reloj original de la estación.', NULL, (SELECT id FROM reading_passages WHERE code = 'L2-RP-01'), 3, TRUE, 'PROVISIONAL', TRUE);
INSERT INTO questions (code, level_id, section, part, question_type, stem, explanation, listening_audio_id, reading_passage_id, group_order, shuffle_options, content_source, active) VALUES ('L2-RP-01-Q4', (SELECT id FROM exam_levels WHERE code = 'LEVEL_2'), 'READING', 'READING_PASSAGE', 'VOCABULARY_IN_CONTEXT', 'The word "donations" in paragraph 2 is closest in meaning to', 'Los libros se reunieron a partir de regalos de la gente: "donations" son donativos.', NULL, (SELECT id FROM reading_passages WHERE code = 'L2-RP-01'), 4, TRUE, 'PROVISIONAL', TRUE);
INSERT INTO questions (code, level_id, section, part, question_type, stem, explanation, listening_audio_id, reading_passage_id, group_order, shuffle_options, content_source, active) VALUES ('L2-RP-01-Q5', (SELECT id FROM exam_levels WHERE code = 'LEVEL_2'), 'READING', 'READING_PASSAGE', 'INFERENCE', 'What can be inferred from Ms. Ortega''s words?', 'Ella dice que la gente también va a encontrarse con sus vecinos: la biblioteca es un punto de reunión.', NULL, (SELECT id FROM reading_passages WHERE code = 'L2-RP-01'), 5, TRUE, 'PROVISIONAL', TRUE);

-- Opciones de respuesta
INSERT INTO question_options (question_id, label, option_text, is_correct, display_order) VALUES
((SELECT id FROM questions WHERE code = 'L1-LA-01-Q1'), 'A', 'Reserve an afternoon slot online', TRUE, 1),
((SELECT id FROM questions WHERE code = 'L1-LA-01-Q1'), 'B', 'Use the equipment in another room', FALSE, 2),
((SELECT id FROM questions WHERE code = 'L1-LA-01-Q1'), 'C', 'Recalibrate it themselves before class', FALSE, 3),
((SELECT id FROM questions WHERE code = 'L1-LA-01-Q1'), 'D', 'Skip that part of the experiment', FALSE, 4),
((SELECT id FROM questions WHERE code = 'L1-LA-02-Q1'), 'A', 'A new plan to turn parking lots into gardens', TRUE, 1),
((SELECT id FROM questions WHERE code = 'L1-LA-02-Q1'), 'B', 'A rise in temperatures across the city', FALSE, 2),
((SELECT id FROM questions WHERE code = 'L1-LA-02-Q1'), 'C', 'The cost of building new parking lots', FALSE, 3),
((SELECT id FROM questions WHERE code = 'L1-LA-02-Q1'), 'D', 'A protest organized by local critics', FALSE, 4),
((SELECT id FROM questions WHERE code = 'L1-LA-03-Q1'), 'A', 'Gather more survey responses', TRUE, 1),
((SELECT id FROM questions WHERE code = 'L1-LA-03-Q1'), 'B', 'Submit the proposal on Friday', FALSE, 2),
((SELECT id FROM questions WHERE code = 'L1-LA-03-Q1'), 'C', 'Look for a different advisor', FALSE, 3),
((SELECT id FROM questions WHERE code = 'L1-LA-03-Q1'), 'D', 'Change the topic of her thesis', FALSE, 4),
((SELECT id FROM questions WHERE code = 'L1-LA-04-Q1'), 'A', 'Maintenance work is being done on a bridge', TRUE, 1),
((SELECT id FROM questions WHERE code = 'L1-LA-04-Q1'), 'B', 'Central Station is temporarily closed', FALSE, 2),
((SELECT id FROM questions WHERE code = 'L1-LA-04-Q1'), 'C', 'The express trains have mechanical problems', FALSE, 3),
((SELECT id FROM questions WHERE code = 'L1-LA-04-Q1'), 'D', 'Harbor Street is flooded', FALSE, 4),
((SELECT id FROM questions WHERE code = 'L1-LB-01-Q1'), 'A', 'Enroll in the statistics course this semester', TRUE, 1),
((SELECT id FROM questions WHERE code = 'L1-LB-01-Q1'), 'B', 'Wait until spring to take statistics', FALSE, 2),
((SELECT id FROM questions WHERE code = 'L1-LB-01-Q1'), 'C', 'Ask the department to waive the prerequisite', FALSE, 3),
((SELECT id FROM questions WHERE code = 'L1-LB-01-Q1'), 'D', 'Take an upper-level course instead', FALSE, 4),
((SELECT id FROM questions WHERE code = 'L1-LB-02-Q1'), 'A', 'She is not entirely pleased with the new schedule', TRUE, 1),
((SELECT id FROM questions WHERE code = 'L1-LB-02-Q1'), 'B', 'She prefers to study late at night', FALSE, 2),
((SELECT id FROM questions WHERE code = 'L1-LB-02-Q1'), 'C', 'She works at the library on weekends', FALSE, 3),
((SELECT id FROM questions WHERE code = 'L1-LB-02-Q1'), 'D', 'She did not know the hours had changed', FALSE, 4),
((SELECT id FROM questions WHERE code = 'L1-LB-03-Q1'), 'A', 'He doubts the new rule applies to them', TRUE, 1),
((SELECT id FROM questions WHERE code = 'L1-LB-03-Q1'), 'B', 'He has already submitted his report online', FALSE, 2),
((SELECT id FROM questions WHERE code = 'L1-LB-03-Q1'), 'C', 'He agrees that electronic submission is easier', FALSE, 3),
((SELECT id FROM questions WHERE code = 'L1-LB-03-Q1'), 'D', 'He plans to ask for an extension', FALSE, 4),
((SELECT id FROM questions WHERE code = 'L1-LC-01-Q1'), 'A', 'A possible problem with the student''s temperature measurements', TRUE, 1),
((SELECT id FROM questions WHERE code = 'L1-LC-01-Q1'), 'B', 'The causes of urban heat islands in general', FALSE, 2),
((SELECT id FROM questions WHERE code = 'L1-LC-01-Q1'), 'C', 'How to install a city weather station', FALSE, 3),
((SELECT id FROM questions WHERE code = 'L1-LC-01-Q1'), 'D', 'The deadline for the student''s final exam', FALSE, 4),
((SELECT id FROM questions WHERE code = 'L1-LC-01-Q2'), 'A', 'On metal poles near bus stops', TRUE, 1),
((SELECT id FROM questions WHERE code = 'L1-LC-01-Q2'), 'B', 'On the roof of the weather station', FALSE, 2),
((SELECT id FROM questions WHERE code = 'L1-LC-01-Q2'), 'C', 'Inside shaded parks downtown', FALSE, 3),
((SELECT id FROM questions WHERE code = 'L1-LC-01-Q2'), 'D', 'On the walls of the science building', FALSE, 4),
((SELECT id FROM questions WHERE code = 'L1-LC-01-Q3'), 'A', 'Adding shields or moving some sensors and comparing the data', TRUE, 1),
((SELECT id FROM questions WHERE code = 'L1-LC-01-Q3'), 'B', 'Replacing all the sensors with new ones', FALSE, 2),
((SELECT id FROM questions WHERE code = 'L1-LC-01-Q3'), 'C', 'Asking for an extension on the draft', FALSE, 3),
((SELECT id FROM questions WHERE code = 'L1-LC-01-Q3'), 'D', 'Using only the weather station data', FALSE, 4),
((SELECT id FROM questions WHERE code = 'L1-LC-01-Q4'), 'A', 'Explaining the limitations clearly is more valuable than impressive results', TRUE, 1),
((SELECT id FROM questions WHERE code = 'L1-LC-01-Q4'), 'B', 'It should be shorter than originally planned', FALSE, 2),
((SELECT id FROM questions WHERE code = 'L1-LC-01-Q4'), 'C', 'It will not be accepted unless the effect is confirmed', FALSE, 3),
((SELECT id FROM questions WHERE code = 'L1-LC-01-Q4'), 'D', 'The methods section is already well written', FALSE, 4),
((SELECT id FROM questions WHERE code = 'L1-LC-02-Q1'), 'A', 'To get advice about internship applications', TRUE, 1),
((SELECT id FROM questions WHERE code = 'L1-LC-02-Q1'), 'B', 'To apply for a job at the career office', FALSE, 2),
((SELECT id FROM questions WHERE code = 'L1-LC-02-Q1'), 'C', 'To change her major to engineering', FALSE, 3),
((SELECT id FROM questions WHERE code = 'L1-LC-02-Q1'), 'D', 'To register for a Thursday class', FALSE, 4),
((SELECT id FROM questions WHERE code = 'L1-LC-02-Q2'), 'A', 'Her cover letter was too general', TRUE, 1),
((SELECT id FROM questions WHERE code = 'L1-LC-02-Q2'), 'B', 'She applied to too many companies', FALSE, 2);
INSERT INTO question_options (question_id, label, option_text, is_correct, display_order) VALUES
((SELECT id FROM questions WHERE code = 'L1-LC-02-Q2'), 'C', 'Her grades in engineering are too low', FALSE, 3),
((SELECT id FROM questions WHERE code = 'L1-LC-02-Q2'), 'D', 'She sent her applications too late', FALSE, 4),
((SELECT id FROM questions WHERE code = 'L1-LC-02-Q3'), 'A', 'A brief follow-up email is acceptable', TRUE, 1),
((SELECT id FROM questions WHERE code = 'L1-LC-02-Q3'), 'B', 'She should call them every week', FALSE, 2),
((SELECT id FROM questions WHERE code = 'L1-LC-02-Q3'), 'C', 'She should wait until the end of summer', FALSE, 3),
((SELECT id FROM questions WHERE code = 'L1-LC-02-Q3'), 'D', 'It would make a bad impression', FALSE, 4),
((SELECT id FROM questions WHERE code = 'L1-LC-02-Q4'), 'A', 'Advisors will review resumes individually', TRUE, 1),
((SELECT id FROM questions WHERE code = 'L1-LC-02-Q4'), 'B', 'Companies will interview students', FALSE, 2),
((SELECT id FROM questions WHERE code = 'L1-LC-02-Q4'), 'C', 'Students will write cover letters as a group', FALSE, 3),
((SELECT id FROM questions WHERE code = 'L1-LC-02-Q4'), 'D', 'Engineers will present their projects', FALSE, 4),
((SELECT id FROM questions WHERE code = 'L2-LA-01-Q1'), 'A', 'His receipt', TRUE, 1),
((SELECT id FROM questions WHERE code = 'L2-LA-01-Q1'), 'B', 'His old glasses', FALSE, 2),
((SELECT id FROM questions WHERE code = 'L2-LA-01-Q1'), 'C', 'His ID card', FALSE, 3),
((SELECT id FROM questions WHERE code = 'L2-LA-01-Q1'), 'D', 'Some money', FALSE, 4),
((SELECT id FROM questions WHERE code = 'L2-LA-02-Q1'), 'A', 'At three in the afternoon', TRUE, 1),
((SELECT id FROM questions WHERE code = 'L2-LA-02-Q1'), 'B', 'At the end of the week', FALSE, 2),
((SELECT id FROM questions WHERE code = 'L2-LA-02-Q1'), 'C', 'Tomorrow morning', FALSE, 3),
((SELECT id FROM questions WHERE code = 'L2-LA-02-Q1'), 'D', 'At closing time', FALSE, 4),
((SELECT id FROM questions WHERE code = 'L2-LA-03-Q1'), 'A', 'Because of the rain', TRUE, 1),
((SELECT id FROM questions WHERE code = 'L2-LA-03-Q1'), 'B', 'Because her bike is broken', FALSE, 2),
((SELECT id FROM questions WHERE code = 'L2-LA-03-Q1'), 'C', 'Because she is late', FALSE, 3),
((SELECT id FROM questions WHERE code = 'L2-LA-03-Q1'), 'D', 'Because the bus is free', FALSE, 4),
((SELECT id FROM questions WHERE code = 'L2-LB-01-Q1'), 'A', 'Eating at a Mexican restaurant', TRUE, 1),
((SELECT id FROM questions WHERE code = 'L2-LB-01-Q1'), 'B', 'Ordering pizza again', FALSE, 2),
((SELECT id FROM questions WHERE code = 'L2-LB-01-Q1'), 'C', 'Cooking dinner at home', FALSE, 3),
((SELECT id FROM questions WHERE code = 'L2-LB-01-Q1'), 'D', 'Waiting until later to eat', FALSE, 4),
((SELECT id FROM questions WHERE code = 'L2-LB-02-Q1'), 'A', 'It was too long', TRUE, 1),
((SELECT id FROM questions WHERE code = 'L2-LB-02-Q1'), 'B', 'It was very exciting', FALSE, 2),
((SELECT id FROM questions WHERE code = 'L2-LB-02-Q1'), 'C', 'The actors were bad', FALSE, 3),
((SELECT id FROM questions WHERE code = 'L2-LB-02-Q1'), 'D', 'He did not see it', FALSE, 4),
((SELECT id FROM questions WHERE code = 'L2-LC-01-Q1'), 'A', 'Plans for a trip to the mountains', TRUE, 1),
((SELECT id FROM questions WHERE code = 'L2-LC-01-Q1'), 'B', 'Buying new clothes for winter', FALSE, 2),
((SELECT id FROM questions WHERE code = 'L2-LC-01-Q1'), 'C', 'Her brother''s new job', FALSE, 3),
((SELECT id FROM questions WHERE code = 'L2-LC-01-Q1'), 'D', 'A problem with their cabin', FALSE, 4),
((SELECT id FROM questions WHERE code = 'L2-LC-01-Q2'), 'A', 'A warm jacket', TRUE, 1),
((SELECT id FROM questions WHERE code = 'L2-LC-01-Q2'), 'B', 'New boots', FALSE, 2),
((SELECT id FROM questions WHERE code = 'L2-LC-01-Q2'), 'C', 'A sleeping bag', FALSE, 3),
((SELECT id FROM questions WHERE code = 'L2-LC-01-Q2'), 'D', 'A map', FALSE, 4),
((SELECT id FROM questions WHERE code = 'L2-LC-01-Q3'), 'A', 'At six in the morning', TRUE, 1),
((SELECT id FROM questions WHERE code = 'L2-LC-01-Q3'), 'B', 'Before lunch', FALSE, 2),
((SELECT id FROM questions WHERE code = 'L2-LC-01-Q3'), 'C', 'On Friday night', FALSE, 3),
((SELECT id FROM questions WHERE code = 'L2-LC-01-Q3'), 'D', 'At noon', FALSE, 4),
((SELECT id FROM questions WHERE code = 'L2-LC-01-Q4'), 'A', 'There are no stores close to the cabin', TRUE, 1),
((SELECT id FROM questions WHERE code = 'L2-LC-01-Q4'), 'B', 'The trip is very long', FALSE, 2),
((SELECT id FROM questions WHERE code = 'L2-LC-01-Q4'), 'C', 'Her brother is hungry', FALSE, 3),
((SELECT id FROM questions WHERE code = 'L2-LC-01-Q4'), 'D', 'Food at the cabin is expensive', FALSE, 4),
((SELECT id FROM questions WHERE code = 'L1-SC-01'), 'A', 'would have noticed', TRUE, 1),
((SELECT id FROM questions WHERE code = 'L1-SC-01'), 'B', 'would notice', FALSE, 2),
((SELECT id FROM questions WHERE code = 'L1-SC-01'), 'C', 'will have noticed', FALSE, 3),
((SELECT id FROM questions WHERE code = 'L1-SC-01'), 'D', 'had noticed', FALSE, 4);
INSERT INTO question_options (question_id, label, option_text, is_correct, display_order) VALUES
((SELECT id FROM questions WHERE code = 'L1-SC-02'), 'A', 'sign', TRUE, 1),
((SELECT id FROM questions WHERE code = 'L1-SC-02'), 'B', 'signs', FALSE, 2),
((SELECT id FROM questions WHERE code = 'L1-SC-02'), 'C', 'signed', FALSE, 3),
((SELECT id FROM questions WHERE code = 'L1-SC-02'), 'D', 'would signing', FALSE, 4),
((SELECT id FROM questions WHERE code = 'L1-SC-03'), 'A', 'did they miss', TRUE, 1),
((SELECT id FROM questions WHERE code = 'L1-SC-03'), 'B', 'they missed', FALSE, 2),
((SELECT id FROM questions WHERE code = 'L1-SC-03'), 'C', 'they did miss', FALSE, 3),
((SELECT id FROM questions WHERE code = 'L1-SC-03'), 'D', 'missed they', FALSE, 4),
((SELECT id FROM questions WHERE code = 'L1-SC-04'), 'A', 'which', TRUE, 1),
((SELECT id FROM questions WHERE code = 'L1-SC-04'), 'B', 'what', FALSE, 2),
((SELECT id FROM questions WHERE code = 'L1-SC-04'), 'C', 'that', FALSE, 3),
((SELECT id FROM questions WHERE code = 'L1-SC-04'), 'D', 'who', FALSE, 4),
((SELECT id FROM questions WHERE code = 'L1-SC-05'), 'A', 'will have been working', TRUE, 1),
((SELECT id FROM questions WHERE code = 'L1-SC-05'), 'B', 'has been working', FALSE, 2),
((SELECT id FROM questions WHERE code = 'L1-SC-05'), 'C', 'will work', FALSE, 3),
((SELECT id FROM questions WHERE code = 'L1-SC-05'), 'D', 'had worked', FALSE, 4),
((SELECT id FROM questions WHERE code = 'L1-SC-06'), 'A', 'Despite', TRUE, 1),
((SELECT id FROM questions WHERE code = 'L1-SC-06'), 'B', 'Although', FALSE, 2),
((SELECT id FROM questions WHERE code = 'L1-SC-06'), 'C', 'Because', FALSE, 3),
((SELECT id FROM questions WHERE code = 'L1-SC-06'), 'D', 'However', FALSE, 4),
((SELECT id FROM questions WHERE code = 'L1-SC-07'), 'A', 'to be stored', TRUE, 1),
((SELECT id FROM questions WHERE code = 'L1-SC-07'), 'B', 'storing them', FALSE, 2),
((SELECT id FROM questions WHERE code = 'L1-SC-07'), 'C', 'to store', FALSE, 3),
((SELECT id FROM questions WHERE code = 'L1-SC-07'), 'D', 'be stored', FALSE, 4),
((SELECT id FROM questions WHERE code = 'L1-SC-08'), 'A', 'have scientists made', TRUE, 1),
((SELECT id FROM questions WHERE code = 'L1-SC-08'), 'B', 'scientists have made', FALSE, 2),
((SELECT id FROM questions WHERE code = 'L1-SC-08'), 'C', 'scientists made', FALSE, 3),
((SELECT id FROM questions WHERE code = 'L1-SC-08'), 'D', 'made scientists', FALSE, 4),
((SELECT id FROM questions WHERE code = 'L1-EI-01'), 'A', 'The number of', FALSE, 1),
((SELECT id FROM questions WHERE code = 'L1-EI-01'), 'B', 'who has enrolled', TRUE, 2),
((SELECT id FROM questions WHERE code = 'L1-EI-01'), 'C', 'in online courses', FALSE, 3),
((SELECT id FROM questions WHERE code = 'L1-EI-01'), 'D', 'increased sharply', FALSE, 4),
((SELECT id FROM questions WHERE code = 'L1-EI-02'), 'A', 'Neither the manager', FALSE, 1),
((SELECT id FROM questions WHERE code = 'L1-EI-02'), 'B', 'nor the employees', FALSE, 2),
((SELECT id FROM questions WHERE code = 'L1-EI-02'), 'C', 'was informed', TRUE, 3),
((SELECT id FROM questions WHERE code = 'L1-EI-02'), 'D', 'in the policy', FALSE, 4),
((SELECT id FROM questions WHERE code = 'L1-EI-03'), 'A', 'Each of the proposals', FALSE, 1),
((SELECT id FROM questions WHERE code = 'L1-EI-03'), 'B', 'were carefully evaluated', TRUE, 2),
((SELECT id FROM questions WHERE code = 'L1-EI-03'), 'C', 'by an independent', FALSE, 3),
((SELECT id FROM questions WHERE code = 'L1-EI-03'), 'D', 'panel of experts', FALSE, 4),
((SELECT id FROM questions WHERE code = 'L1-EI-04'), 'A', 'Having finished', FALSE, 1),
((SELECT id FROM questions WHERE code = 'L1-EI-04'), 'B', 'the experiment', FALSE, 2),
((SELECT id FROM questions WHERE code = 'L1-EI-04'), 'C', 'the results were sent', TRUE, 3),
((SELECT id FROM questions WHERE code = 'L1-EI-04'), 'D', 'for review', FALSE, 4),
((SELECT id FROM questions WHERE code = 'L1-EI-05'), 'A', 'The professor suggested', FALSE, 1),
((SELECT id FROM questions WHERE code = 'L1-EI-05'), 'B', 'should to revise', TRUE, 2),
((SELECT id FROM questions WHERE code = 'L1-EI-05'), 'C', 'the introduction', FALSE, 3),
((SELECT id FROM questions WHERE code = 'L1-EI-05'), 'D', 'before submitting it', FALSE, 4),
((SELECT id FROM questions WHERE code = 'L1-EI-06'), 'A', 'Despite of', TRUE, 1),
((SELECT id FROM questions WHERE code = 'L1-EI-06'), 'B', 'the heavy rain', FALSE, 2);
INSERT INTO question_options (question_id, label, option_text, is_correct, display_order) VALUES
((SELECT id FROM questions WHERE code = 'L1-EI-06'), 'C', 'continued collecting', FALSE, 3),
((SELECT id FROM questions WHERE code = 'L1-EI-06'), 'D', 'samples', FALSE, 4),
((SELECT id FROM questions WHERE code = 'L2-SC-01'), 'A', 'goes', TRUE, 1),
((SELECT id FROM questions WHERE code = 'L2-SC-01'), 'B', 'go', FALSE, 2),
((SELECT id FROM questions WHERE code = 'L2-SC-01'), 'C', 'going', FALSE, 3),
((SELECT id FROM questions WHERE code = 'L2-SC-01'), 'D', 'gone', FALSE, 4),
((SELECT id FROM questions WHERE code = 'L2-SC-02'), 'A', 'were having', TRUE, 1),
((SELECT id FROM questions WHERE code = 'L2-SC-02'), 'B', 'have', FALSE, 2),
((SELECT id FROM questions WHERE code = 'L2-SC-02'), 'C', 'are having', FALSE, 3),
((SELECT id FROM questions WHERE code = 'L2-SC-02'), 'D', 'had have', FALSE, 4),
((SELECT id FROM questions WHERE code = 'L2-SC-03'), 'A', 'heavier', TRUE, 1),
((SELECT id FROM questions WHERE code = 'L2-SC-03'), 'B', 'more heavy', FALSE, 2),
((SELECT id FROM questions WHERE code = 'L2-SC-03'), 'C', 'heaviest', FALSE, 3),
((SELECT id FROM questions WHERE code = 'L2-SC-03'), 'D', 'heavy', FALSE, 4),
((SELECT id FROM questions WHERE code = 'L2-SC-04'), 'A', 'since', TRUE, 1),
((SELECT id FROM questions WHERE code = 'L2-SC-04'), 'B', 'for', FALSE, 2),
((SELECT id FROM questions WHERE code = 'L2-SC-04'), 'C', 'from', FALSE, 3),
((SELECT id FROM questions WHERE code = 'L2-SC-04'), 'D', 'during', FALSE, 4),
((SELECT id FROM questions WHERE code = 'L2-SC-05'), 'A', 'rains', TRUE, 1),
((SELECT id FROM questions WHERE code = 'L2-SC-05'), 'B', 'will rain', FALSE, 2),
((SELECT id FROM questions WHERE code = 'L2-SC-05'), 'C', 'rained', FALSE, 3),
((SELECT id FROM questions WHERE code = 'L2-SC-05'), 'D', 'raining', FALSE, 4),
((SELECT id FROM questions WHERE code = 'L2-SC-06'), 'A', 'any', TRUE, 1),
((SELECT id FROM questions WHERE code = 'L2-SC-06'), 'B', 'some', FALSE, 2),
((SELECT id FROM questions WHERE code = 'L2-SC-06'), 'C', 'many', FALSE, 3),
((SELECT id FROM questions WHERE code = 'L2-SC-06'), 'D', 'a', FALSE, 4),
((SELECT id FROM questions WHERE code = 'L2-EI-01'), 'A', 'My brother', FALSE, 1),
((SELECT id FROM questions WHERE code = 'L2-EI-01'), 'B', 'don''t like', TRUE, 2),
((SELECT id FROM questions WHERE code = 'L2-EI-01'), 'C', 'to wake up', FALSE, 3),
((SELECT id FROM questions WHERE code = 'L2-EI-01'), 'D', 'on weekends', FALSE, 4),
((SELECT id FROM questions WHERE code = 'L2-EI-02'), 'A', 'Yesterday', FALSE, 1),
((SELECT id FROM questions WHERE code = 'L2-EI-02'), 'B', 'I go', TRUE, 2),
((SELECT id FROM questions WHERE code = 'L2-EI-02'), 'C', 'to the supermarket', FALSE, 3),
((SELECT id FROM questions WHERE code = 'L2-EI-02'), 'D', 'with my mother', FALSE, 4),
((SELECT id FROM questions WHERE code = 'L2-EI-03'), 'A', 'There are', FALSE, 1),
((SELECT id FROM questions WHERE code = 'L2-EI-03'), 'B', 'many informations', TRUE, 2),
((SELECT id FROM questions WHERE code = 'L2-EI-03'), 'C', 'about the course', FALSE, 3),
((SELECT id FROM questions WHERE code = 'L2-EI-03'), 'D', 'on the website', FALSE, 4),
((SELECT id FROM questions WHERE code = 'L2-EI-04'), 'A', 'She is', FALSE, 1),
((SELECT id FROM questions WHERE code = 'L2-EI-04'), 'B', 'more taller', TRUE, 2),
((SELECT id FROM questions WHERE code = 'L2-EI-04'), 'C', 'than', FALSE, 3),
((SELECT id FROM questions WHERE code = 'L2-EI-04'), 'D', 'her older sister', FALSE, 4),
((SELECT id FROM questions WHERE code = 'L1-RP-01-Q1'), 'A', 'How and why deep-sea animals produce light, and how it is studied', TRUE, 1),
((SELECT id FROM questions WHERE code = 'L1-RP-01-Q1'), 'B', 'The chemical structure of the enzyme luciferase', FALSE, 2),
((SELECT id FROM questions WHERE code = 'L1-RP-01-Q1'), 'C', 'The dangers that deep-sea exploration poses to researchers', FALSE, 3),
((SELECT id FROM questions WHERE code = 'L1-RP-01-Q1'), 'D', 'The hunting techniques of the anglerfish', FALSE, 4),
((SELECT id FROM questions WHERE code = 'L1-RP-01-Q2'), 'A', 'To confuse attackers while they escape', TRUE, 1),
((SELECT id FROM questions WHERE code = 'L1-RP-01-Q2'), 'B', 'To attract prey toward them', FALSE, 2),
((SELECT id FROM questions WHERE code = 'L1-RP-01-Q2'), 'C', 'To communicate with other shrimp', FALSE, 3),
((SELECT id FROM questions WHERE code = 'L1-RP-01-Q2'), 'D', 'To find food in the dark', FALSE, 4);
INSERT INTO question_options (question_id, label, option_text, is_correct, display_order) VALUES
((SELECT id FROM questions WHERE code = 'L1-RP-01-Q3'), 'A', 'not obvious', TRUE, 1),
((SELECT id FROM questions WHERE code = 'L1-RP-01-Q3'), 'B', 'dangerous', FALSE, 2),
((SELECT id FROM questions WHERE code = 'L1-RP-01-Q3'), 'C', 'common', FALSE, 3),
((SELECT id FROM questions WHERE code = 'L1-RP-01-Q3'), 'D', 'simple', FALSE, 4),
((SELECT id FROM questions WHERE code = 'L1-RP-01-Q4'), 'A', 'It is most useful for animals that are seen from below', TRUE, 1),
((SELECT id FROM questions WHERE code = 'L1-RP-01-Q4'), 'B', 'It is used mainly by predators to catch prey', FALSE, 2),
((SELECT id FROM questions WHERE code = 'L1-RP-01-Q4'), 'C', 'It only works in complete darkness', FALSE, 3),
((SELECT id FROM questions WHERE code = 'L1-RP-01-Q4'), 'D', 'It requires light from the vehicles of researchers', FALSE, 4),
((SELECT id FROM questions WHERE code = 'L1-RP-01-Q5'), 'A', 'To show that studying bioluminescence has practical uses', TRUE, 1),
((SELECT id FROM questions WHERE code = 'L1-RP-01-Q5'), 'B', 'To criticize the cost of deep-sea exploration', FALSE, 2),
((SELECT id FROM questions WHERE code = 'L1-RP-01-Q5'), 'C', 'To explain how diseases spread in the ocean', FALSE, 3),
((SELECT id FROM questions WHERE code = 'L1-RP-01-Q5'), 'D', 'To compare doctors with marine biologists', FALSE, 4),
((SELECT id FROM questions WHERE code = 'L1-RP-02-Q1'), 'A', 'The time varies widely from person to person', TRUE, 1),
((SELECT id FROM questions WHERE code = 'L1-RP-02-Q1'), 'B', 'Exactly twenty-one days', FALSE, 2),
((SELECT id FROM questions WHERE code = 'L1-RP-02-Q1'), 'C', 'At least two hundred days', FALSE, 3),
((SELECT id FROM questions WHERE code = 'L1-RP-02-Q1'), 'D', 'Less than three weeks in most cases', FALSE, 4),
((SELECT id FROM questions WHERE code = 'L1-RP-02-Q2'), 'A', 'regions of the brain', TRUE, 1),
((SELECT id FROM questions WHERE code = 'L1-RP-02-Q2'), 'B', 'habits', FALSE, 2),
((SELECT id FROM questions WHERE code = 'L1-RP-02-Q2'), 'C', 'people', FALSE, 3),
((SELECT id FROM questions WHERE code = 'L1-RP-02-Q2'), 'D', 'goals', FALSE, 4),
((SELECT id FROM questions WHERE code = 'L1-RP-02-Q3'), 'A', 'They may find it easier to change their routines', TRUE, 1),
((SELECT id FROM questions WHERE code = 'L1-RP-02-Q3'), 'B', 'They usually lose their motivation to exercise', FALSE, 2),
((SELECT id FROM questions WHERE code = 'L1-RP-02-Q3'), 'C', 'They form habits in exactly the same way as before', FALSE, 3),
((SELECT id FROM questions WHERE code = 'L1-RP-02-Q3'), 'D', 'They should avoid starting new jobs', FALSE, 4),
((SELECT id FROM questions WHERE code = 'L1-RP-02-Q4'), 'A', 'happen at the same time', TRUE, 1),
((SELECT id FROM questions WHERE code = 'L1-RP-02-Q4'), 'B', 'be replaced', FALSE, 2),
((SELECT id FROM questions WHERE code = 'L1-RP-02-Q4'), 'C', 'be avoided', FALSE, 3),
((SELECT id FROM questions WHERE code = 'L1-RP-02-Q4'), 'D', 'become difficult', FALSE, 4),
((SELECT id FROM questions WHERE code = 'L1-RP-02-Q5'), 'A', 'To present a limitation of focusing only on habits', TRUE, 1),
((SELECT id FROM questions WHERE code = 'L1-RP-02-Q5'), 'B', 'To prove that habits cannot be changed', FALSE, 2),
((SELECT id FROM questions WHERE code = 'L1-RP-02-Q5'), 'C', 'To reject the habit discontinuity effect', FALSE, 3),
((SELECT id FROM questions WHERE code = 'L1-RP-02-Q5'), 'D', 'To describe a new study about motivation', FALSE, 4),
((SELECT id FROM questions WHERE code = 'L2-RP-01-Q1'), 'A', 'A new library and how it helps a small town', TRUE, 1),
((SELECT id FROM questions WHERE code = 'L2-RP-01-Q1'), 'B', 'The history of trains in Riverside', FALSE, 2),
((SELECT id FROM questions WHERE code = 'L2-RP-01-Q1'), 'C', 'How to become a library volunteer', FALSE, 3),
((SELECT id FROM questions WHERE code = 'L2-RP-01-Q1'), 'D', 'A garden behind an old building', FALSE, 4),
((SELECT id FROM questions WHERE code = 'L2-RP-01-Q2'), 'A', 'In an old train station', TRUE, 1),
((SELECT id FROM questions WHERE code = 'L2-RP-01-Q2'), 'B', 'In the city center', FALSE, 2),
((SELECT id FROM questions WHERE code = 'L2-RP-01-Q2'), 'C', 'Next to the school', FALSE, 3),
((SELECT id FROM questions WHERE code = 'L2-RP-01-Q2'), 'D', 'In a new building by the river', FALSE, 4),
((SELECT id FROM questions WHERE code = 'L2-RP-01-Q3'), 'A', 'the original station clock', TRUE, 1),
((SELECT id FROM questions WHERE code = 'L2-RP-01-Q3'), 'B', 'the building', FALSE, 2),
((SELECT id FROM questions WHERE code = 'L2-RP-01-Q3'), 'C', 'the shelves', FALSE, 3),
((SELECT id FROM questions WHERE code = 'L2-RP-01-Q3'), 'D', 'the donations', FALSE, 4),
((SELECT id FROM questions WHERE code = 'L2-RP-01-Q4'), 'A', 'gifts', TRUE, 1),
((SELECT id FROM questions WHERE code = 'L2-RP-01-Q4'), 'B', 'loans', FALSE, 2),
((SELECT id FROM questions WHERE code = 'L2-RP-01-Q4'), 'C', 'sales', FALSE, 3),
((SELECT id FROM questions WHERE code = 'L2-RP-01-Q4'), 'D', 'orders', FALSE, 4),
((SELECT id FROM questions WHERE code = 'L2-RP-01-Q5'), 'A', 'The library has become a place for people to socialize', TRUE, 1),
((SELECT id FROM questions WHERE code = 'L2-RP-01-Q5'), 'B', 'Most visitors do not like reading', FALSE, 2);
INSERT INTO question_options (question_id, label, option_text, is_correct, display_order) VALUES
((SELECT id FROM questions WHERE code = 'L2-RP-01-Q5'), 'C', 'The library needs more volunteers', FALSE, 3),
((SELECT id FROM questions WHERE code = 'L2-RP-01-Q5'), 'D', 'The library will close next year', FALSE, 4);

-- Speaking (tiempos de preparación y respuesta provisionales, §7.3)
INSERT INTO speaking_tasks (code, level_id, task_number, task_type, prompt, reading_text, reference_audio_path, reference_audio_seconds, prep_seconds, response_seconds, keywords, content_source, active) VALUES ('L1-SP-01', (SELECT id FROM exam_levels WHERE code = 'LEVEL_1'), 1, 'READ_ALOUD', 'Read the following text aloud. First, listen to the reference recording.', 'Many universities now encourage students to take part in research during their first years of study. Working in a laboratory allows them to apply theoretical knowledge, develop critical thinking, and build professional relationships with faculty members. These experiences often help students decide which field they want to pursue.', 'provisional/L1-SP-01.wav', 18.69, 30, 60, NULL, 'PROVISIONAL', TRUE);
INSERT INTO speaking_tasks (code, level_id, task_number, task_type, prompt, reading_text, reference_audio_path, reference_audio_seconds, prep_seconds, response_seconds, keywords, content_source, active) VALUES ('L1-SP-02', (SELECT id FROM exam_levels WHERE code = 'LEVEL_1'), 2, 'INDEPENDENT', 'Some people believe that university education should be free for everyone. Others think students should pay for part of it. Which view do you agree with? Explain your opinion with specific reasons and examples.', NULL, NULL, NULL, 30, 60, 'university,free,pay,education,students,cost,government,tuition,opportunity,money', 'PROVISIONAL', TRUE);
INSERT INTO speaking_tasks (code, level_id, task_number, task_type, prompt, reading_text, reference_audio_path, reference_audio_seconds, prep_seconds, response_seconds, keywords, content_source, active) VALUES ('L1-SP-03', (SELECT id FROM exam_levels WHERE code = 'LEVEL_1'), 3, 'INDEPENDENT', 'Describe a technology that has changed the way people learn. Explain how it has changed learning and whether you think the change has been positive overall.', NULL, NULL, NULL, 30, 60, 'technology,learn,learning,internet,online,students,information,positive,change,access', 'PROVISIONAL', TRUE);
INSERT INTO speaking_tasks (code, level_id, task_number, task_type, prompt, reading_text, reference_audio_path, reference_audio_seconds, prep_seconds, response_seconds, keywords, content_source, active) VALUES ('L1-SP-04', (SELECT id FROM exam_levels WHERE code = 'LEVEL_1'), 4, 'INTEGRATED', 'Ana and Leo are working on a group project that is due in three days. Ana wants to divide the tasks and work separately to save time. Leo thinks they should meet every day to make sure the final report is consistent. Describe the problem, propose a solution, and explain why it would work.', NULL, NULL, NULL, 30, 60, 'project,divide,tasks,meet,report,time,deadline,consistent,team,solution', 'PROVISIONAL', TRUE);
INSERT INTO speaking_tasks (code, level_id, task_number, task_type, prompt, reading_text, reference_audio_path, reference_audio_seconds, prep_seconds, response_seconds, keywords, content_source, active) VALUES ('L2-SP-01', (SELECT id FROM exam_levels WHERE code = 'LEVEL_2'), 1, 'READ_ALOUD', 'Read the following text aloud. First, listen to the reference recording.', 'On weekends, I like to visit the park near my house. I usually go in the morning, when it is quiet. I walk around the lake, look at the birds, and sometimes I read a book under a big tree.', 'provisional/L2-SP-01.wav', 10.89, 30, 60, NULL, 'PROVISIONAL', TRUE);
INSERT INTO speaking_tasks (code, level_id, task_number, task_type, prompt, reading_text, reference_audio_path, reference_audio_seconds, prep_seconds, response_seconds, keywords, content_source, active) VALUES ('L2-SP-02', (SELECT id FROM exam_levels WHERE code = 'LEVEL_2'), 2, 'INDEPENDENT', 'What is your favorite place in your city? Describe it and explain why you like it.', NULL, NULL, NULL, 30, 60, 'place,city,like,favorite,because,go,people,beautiful,visit,time', 'PROVISIONAL', TRUE);
INSERT INTO speaking_tasks (code, level_id, task_number, task_type, prompt, reading_text, reference_audio_path, reference_audio_seconds, prep_seconds, response_seconds, keywords, content_source, active) VALUES ('L2-SP-03', (SELECT id FROM exam_levels WHERE code = 'LEVEL_2'), 3, 'INDEPENDENT', 'Do you prefer to study alone or with friends? Give reasons for your answer.', NULL, NULL, NULL, 30, 60, 'study,alone,friends,prefer,because,help,quiet,learn,focus,together', 'PROVISIONAL', TRUE);
INSERT INTO speaking_tasks (code, level_id, task_number, task_type, prompt, reading_text, reference_audio_path, reference_audio_seconds, prep_seconds, response_seconds, keywords, content_source, active) VALUES ('L2-SP-04', (SELECT id FROM exam_levels WHERE code = 'LEVEL_2'), 4, 'INTEGRATED', 'Two friends want to go out on Saturday. Sara wants to go to the cinema, but Tom wants to play soccer in the park. Describe their problem and suggest a solution. Explain why it is a good idea.', NULL, NULL, NULL, 30, 60, 'cinema,soccer,park,saturday,friends,movie,both,time,afternoon,idea', 'PROVISIONAL', TRUE);
