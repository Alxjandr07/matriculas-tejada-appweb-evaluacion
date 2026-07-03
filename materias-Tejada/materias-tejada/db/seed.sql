INSERT INTO usuarios (username, password_hash, rol)
VALUES ('admin', '$2b$10$kVEy4WHkSAl/ojkpdjSHt.Q6LUKOqKjp0K4orSe3InIRDjBxGvpeG', 'ADMIN')
ON CONFLICT (username) DO NOTHING;

INSERT INTO materias (codigo, nombre, creditos, semestre, activa) VALUES
    ('APW501', 'Aplicaciones Web', 4, 5, TRUE),
    ('MMS601', 'Modelos Matematicos y Simulacion', 4, 6, TRUE),
    ('CSW601', 'Construccion de Software', 5, 6, TRUE)
ON CONFLICT (codigo) DO NOTHING;
