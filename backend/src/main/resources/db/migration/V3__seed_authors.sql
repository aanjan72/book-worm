-- V3__seed_authors.sql
INSERT INTO authors (id, name, biography) VALUES
  (gen_random_uuid(), 'Frank Herbert',      'American science fiction author best known for the Dune series.'),
  (gen_random_uuid(), 'J.K. Rowling',       'British author famous for the Harry Potter fantasy series.'),
  (gen_random_uuid(), 'Agatha Christie',    'English crime novelist known as the Queen of Mystery.'),
  (gen_random_uuid(), 'George Orwell',      'English novelist known for Nineteen Eighty-Four and Animal Farm.'),
  (gen_random_uuid(), 'Jane Austen',        'English novelist known for social realism and romantic fiction.'),
  (gen_random_uuid(), 'Stephen King',       'American author of horror, supernatural fiction, and thrillers.'),
  (gen_random_uuid(), 'Yuval Noah Harari',  'Israeli historian and author of Sapiens and Homo Deus.'),
  (gen_random_uuid(), 'Chimamanda Ngozi Adichie', 'Nigerian author known for Americanah and Half of a Yellow Sun.'),
  (gen_random_uuid(), 'Paulo Coelho',       'Brazilian novelist known for The Alchemist.'),
  (gen_random_uuid(), 'Malcolm Gladwell',   'Canadian journalist and author of Outliers and Tipping Point.');
