-- V4__seed_publishers.sql
INSERT INTO publishers (id, name, description, website) VALUES
  (gen_random_uuid(), 'Penguin Random House', 'World''s largest trade book publisher.',           'https://www.penguinrandomhouse.com'),
  (gen_random_uuid(), 'HarperCollins',        'One of the world''s largest publishing companies.', 'https://www.harpercollins.com'),
  (gen_random_uuid(), 'Simon & Schuster',     'Major US publisher of books across all genres.',   'https://www.simonandschuster.com'),
  (gen_random_uuid(), 'Bloomsbury',           'British publisher known for Harry Potter series.', 'https://www.bloomsbury.com'),
  (gen_random_uuid(), 'Oxford University Press', 'Academic publisher associated with Oxford University.', 'https://www.oup.com');
