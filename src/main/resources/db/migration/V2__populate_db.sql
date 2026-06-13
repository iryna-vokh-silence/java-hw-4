INSERT INTO client (name) VALUES
    ('Alice Johnson'),
    ('Bob Smith'),
    ('Carol White'),
    ('David Brown'),
    ('Eva Martinez'),
    ('Frank Wilson'),
    ('Grace Lee'),
    ('Henry Taylor'),
    ('Isabel Davis'),
    ('Jack Anderson');

INSERT INTO planet (id, name) VALUES
    ('MARS',    'Mars'),
    ('EARTH',   'Earth'),
    ('VENUS',   'Venus'),
    ('JUPITER', 'Jupiter'),
    ('SATURN',  'Saturn');

INSERT INTO ticket (created_at, client_id, from_planet_id, to_planet_id) VALUES
    ('2024-01-15 10:30:00', 1,  'EARTH',   'MARS'),
    ('2024-01-16 14:45:00', 2,  'MARS',    'VENUS'),
    ('2024-01-17 09:00:00', 3,  'VENUS',   'JUPITER'),
    ('2024-01-18 16:20:00', 4,  'JUPITER', 'SATURN'),
    ('2024-01-19 11:15:00', 5,  'SATURN',  'EARTH'),
    ('2024-01-20 13:30:00', 6,  'EARTH',   'VENUS'),
    ('2024-01-21 08:45:00', 7,  'MARS',    'SATURN'),
    ('2024-01-22 17:00:00', 8,  'VENUS',   'EARTH'),
    ('2024-01-23 10:00:00', 9,  'JUPITER', 'MARS'),
    ('2024-01-24 15:30:00', 10, 'SATURN',  'VENUS');
