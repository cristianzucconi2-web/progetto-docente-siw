-- ============================================================
-- SIW Calcio — Dati di seed iniziali
-- NOTA: Questi INSERT vengono eseguiti SOLO se il DB è vuoto.
-- Il DataLoader si occupa del caricamento programmatico completo.
-- ============================================================

-- 1. Utente Admin e Credenziali
-- Password: "admin123" (BCrypt hash)
INSERT INTO users (id, name, surname, email)
    SELECT nextval('users_seq'), 'Amministratore', 'Sistema', 'admin@siwcalcio.it'
    WHERE NOT EXISTS (SELECT 1 FROM credentials WHERE username = 'admin');

INSERT INTO credentials (id, username, password, role, user_id)
    SELECT nextval('credentials_seq'), 'admin', '$2a$10$lQpf/73orx5T3TBzbu.xNOXFgODGsR4wc39vTGc6Hbt8cdQVza.Pq', 'ADMIN', (SELECT id FROM users WHERE email = 'admin@siwcalcio.it')
    WHERE NOT EXISTS (SELECT 1 FROM credentials WHERE username = 'admin');

-- 2. Arbitri di test
INSERT INTO arbitro (id, codice_arbitrale, cognome, nome)
    SELECT nextval('arbitro_seq'), 'ARB001', 'Rossi', 'Mario'
    WHERE NOT EXISTS (SELECT 1 FROM arbitro WHERE codice_arbitrale = 'ARB001');

INSERT INTO arbitro (id, codice_arbitrale, cognome, nome)
    SELECT nextval('arbitro_seq'), 'ARB002', 'Bianchi', 'Luca'
    WHERE NOT EXISTS (SELECT 1 FROM arbitro WHERE codice_arbitrale = 'ARB002');

INSERT INTO arbitro (id, codice_arbitrale, cognome, nome)
    SELECT nextval('arbitro_seq'), 'ARB003', 'Verdi', 'Antonio'
    WHERE NOT EXISTS (SELECT 1 FROM arbitro WHERE codice_arbitrale = 'ARB003');