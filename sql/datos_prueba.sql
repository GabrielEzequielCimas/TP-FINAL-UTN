-- datos de prueba para desarrollo, correr despues de ESQUEMA.sql
--   mysql -u root -p sigab < sql/datos_prueba.sql
--
-- un usuario por rol, todos con clave Admin1234!, una carrera con sus materias
-- no usar en el vps sin cambiar las claves
-- hash generado con PasswordUtil (ver README)

USE sigab;
SET NAMES utf8mb4;

INSERT INTO usuario (legajo, nombre, apellido, dni, email, nombre_usuario, password_hash, rol_id)
SELECT d.legajo, d.nombre, d.apellido, d.dni, d.email, d.nombre_usuario,
       '$2a$12$3lgMbI3cmfdJ7gZkVpJdUOT0mWCSEWEdW.6WaeIgIF.TfmsxgQ.Uy', r.rol_id
FROM (
  SELECT 'PRB-001' AS legajo, 'Admin' AS nombre, 'Prueba' AS apellido, '90000001' AS dni,
         'admin@sigab.local' AS email, 'admin' AS nombre_usuario, 'Administrador' AS rol
  UNION ALL SELECT 'PRB-002', 'Tesorería',    'Prueba', '90000002', 'tesoreria@sigab.local',   'tesoreria',   'Tesoreria'
  UNION ALL SELECT 'PRB-003', 'Académico',    'Prueba', '90000003', 'academico@sigab.local',   'academico',   'Academico'
  UNION ALL SELECT 'PRB-004', 'Comité Becas', 'Prueba', '90000004', 'comitebecas@sigab.local', 'comitebecas', 'Comite Becas'
  UNION ALL SELECT 'PRB-005', 'Auditor',      'Prueba', '90000005', 'auditor@sigab.local',     'auditor',     'Auditor'
) d
JOIN rol r ON r.nombre = d.rol;



INSERT INTO carrera (codigo, nombre, duracion_anios) VALUES
  ('TUP', 'Tecnicatura Universitaria en Programación', 2);

INSERT INTO materia (codigo, nombre) VALUES
  -- 1er año
  ('ASO',   'Arquitectura y Sistemas Operativos'),
  ('BD1',   'Base de Datos I'),
  ('ING1',  'Inglés I'),
  ('MAT',   'Matemática'),
  ('OE',    'Organización Empresarial'),
  ('PYE',   'Probabilidad y Estadística'),
  ('PROG1', 'Programación I'),
  ('PROG2', 'Programación II'),
  -- 2do año
  ('BD2',   'Base de Datos II'),
  ('GDS',   'Gestión de Desarrollo de Software'),
  ('ING2',  'Inglés II'),
  ('IAD',   'Introducción al Análisis de Datos'),
  ('LEG',   'Legislación'),
  ('MS1',   'Metodología de Sistemas I'),
  ('MS2',   'Metodología de Sistemas II'),
  ('PROG3', 'Programación III'),
  ('PROG4', 'Programación IV'),
  ('TFI',   'Trabajo Final Integrador');
