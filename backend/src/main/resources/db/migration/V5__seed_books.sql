-- V5__seed_books.sql
-- Uses CTEs to reference previously seeded authors, publishers, and categories by name

DO $$
DECLARE
  -- Publishers
  pub_penguin   UUID := (SELECT id FROM publishers WHERE name = 'Penguin Random House');
  pub_harper    UUID := (SELECT id FROM publishers WHERE name = 'HarperCollins');
  pub_simon     UUID := (SELECT id FROM publishers WHERE name = 'Simon & Schuster');
  pub_bloom     UUID := (SELECT id FROM publishers WHERE name = 'Bloomsbury');

  -- Authors
  auth_herbert  UUID := (SELECT id FROM authors WHERE name = 'Frank Herbert');
  auth_rowling  UUID := (SELECT id FROM authors WHERE name = 'J.K. Rowling');
  auth_christie UUID := (SELECT id FROM authors WHERE name = 'Agatha Christie');
  auth_orwell   UUID := (SELECT id FROM authors WHERE name = 'George Orwell');
  auth_austen   UUID := (SELECT id FROM authors WHERE name = 'Jane Austen');
  auth_king     UUID := (SELECT id FROM authors WHERE name = 'Stephen King');
  auth_harari   UUID := (SELECT id FROM authors WHERE name = 'Yuval Noah Harari');
  auth_adichie  UUID := (SELECT id FROM authors WHERE name = 'Chimamanda Ngozi Adichie');
  auth_coelho   UUID := (SELECT id FROM authors WHERE name = 'Paulo Coelho');
  auth_gladwell UUID := (SELECT id FROM authors WHERE name = 'Malcolm Gladwell');

  -- Categories
  cat_scifi     UUID := (SELECT id FROM categories WHERE slug = 'science-fiction');
  cat_fantasy   UUID := (SELECT id FROM categories WHERE slug = 'fantasy');
  cat_mystery   UUID := (SELECT id FROM categories WHERE slug = 'mystery');
  cat_scifi2    UUID := (SELECT id FROM categories WHERE slug = 'science-fiction');
  cat_selfhelp  UUID := (SELECT id FROM categories WHERE slug = 'self-help');
  cat_bio       UUID := (SELECT id FROM categories WHERE slug = 'biography');
  cat_romance   UUID := (SELECT id FROM categories WHERE slug = 'romance');
  cat_ya        UUID := (SELECT id FROM categories WHERE slug = 'young-adult');
  cat_science   UUID := (SELECT id FROM categories WHERE slug = 'science');
  cat_biz       UUID := (SELECT id FROM categories WHERE slug = 'business-economics');

  -- Book IDs
  book_dune     UUID := gen_random_uuid();
  book_hp1      UUID := gen_random_uuid();
  book_orient   UUID := gen_random_uuid();
  book_1984     UUID := gen_random_uuid();
  book_pride    UUID := gen_random_uuid();
  book_shining  UUID := gen_random_uuid();
  book_sapiens  UUID := gen_random_uuid();
  book_americanah UUID := gen_random_uuid();
  book_alchemist UUID := gen_random_uuid();
  book_outliers UUID := gen_random_uuid();

BEGIN
  -- Dune
  INSERT INTO books (id, title, publisher_id, description, language, isbn, page_count, published_date, cover_image_url, average_rating, total_reviews, total_sales, is_available)
  VALUES (book_dune, 'Dune', pub_penguin,
    'Set on the desert planet Arrakis, Dune is the story of the boy Paul Atreides, heir to a noble family tasked with ruling an inhospitable world where the only thing of value is the spice melange.',
    'English', '9780441013593', 896, '1965-08-01', 'https://covers.openlibrary.org/b/isbn/9780441013593-L.jpg',
    4.8, 1203, 8750, true);
  INSERT INTO book_formats (id, book_id, format_type, price) VALUES (gen_random_uuid(), book_dune, 'PAPERBACK', 12.99), (gen_random_uuid(), book_dune, 'EBOOK', 7.99), (gen_random_uuid(), book_dune, 'HARDCOVER', 24.99);
  INSERT INTO book_authors (book_id, author_id, sort_order) VALUES (book_dune, auth_herbert, 1);
  INSERT INTO book_categories (book_id, category_id) VALUES (book_dune, cat_scifi);

  -- Harry Potter and the Philosopher's Stone
  INSERT INTO books (id, title, publisher_id, description, language, isbn, page_count, published_date, cover_image_url, average_rating, total_reviews, total_sales, is_available)
  VALUES (book_hp1, 'Harry Potter and the Philosopher''s Stone', pub_bloom,
    'Harry Potter has never even heard of Hogwarts when the letters start dropping on the doormat. Addressed in green ink on yellowish parchment with a purple seal, they are swiftly confiscated by his real parents.',
    'English', '9780747532743', 352, '1997-06-26', 'https://covers.openlibrary.org/b/isbn/9780747532743-L.jpg',
    4.9, 24500, 55000, true);
  INSERT INTO book_formats (id, book_id, format_type, price) VALUES (gen_random_uuid(), book_hp1, 'PAPERBACK', 9.99), (gen_random_uuid(), book_hp1, 'EBOOK', 6.99), (gen_random_uuid(), book_hp1, 'HARDCOVER', 19.99), (gen_random_uuid(), book_hp1, 'AUDIOBOOK', 14.99);
  INSERT INTO book_authors (book_id, author_id, sort_order) VALUES (book_hp1, auth_rowling, 1);
  INSERT INTO book_categories (book_id, category_id) VALUES (book_hp1, cat_fantasy), (book_hp1, cat_ya);

  -- Murder on the Orient Express
  INSERT INTO books (id, title, publisher_id, description, language, isbn, page_count, published_date, cover_image_url, average_rating, total_reviews, total_sales, is_available)
  VALUES (book_orient, 'Murder on the Orient Express', pub_harper,
    'Just after midnight, a snowdrift stops the Orient Express in its tracks. The luxurious train is surprisingly full for the time of year, but by the morning it is one passenger fewer.',
    'English', '9780062693662', 256, '1934-01-01', 'https://covers.openlibrary.org/b/isbn/9780062693662-L.jpg',
    4.7, 8900, 12400, true);
  INSERT INTO book_formats (id, book_id, format_type, price) VALUES (gen_random_uuid(), book_orient, 'PAPERBACK', 10.99), (gen_random_uuid(), book_orient, 'EBOOK', 5.99);
  INSERT INTO book_authors (book_id, author_id, sort_order) VALUES (book_orient, auth_christie, 1);
  INSERT INTO book_categories (book_id, category_id) VALUES (book_orient, cat_mystery);

  -- 1984
  INSERT INTO books (id, title, publisher_id, description, language, isbn, page_count, published_date, cover_image_url, average_rating, total_reviews, total_sales, is_available)
  VALUES (book_1984, 'Nineteen Eighty-Four', pub_penguin,
    'A dystopian social science fiction novel set in Airstrip One, a province of the superstate Oceania in a world of perpetual war, omnipresent government surveillance, and public manipulation.',
    'English', '9780451524935', 328, '1949-06-08', 'https://covers.openlibrary.org/b/isbn/9780451524935-L.jpg',
    4.6, 18200, 31000, true);
  INSERT INTO book_formats (id, book_id, format_type, price) VALUES (gen_random_uuid(), book_1984, 'PAPERBACK', 8.99), (gen_random_uuid(), book_1984, 'EBOOK', 4.99);
  INSERT INTO book_authors (book_id, author_id, sort_order) VALUES (book_1984, auth_orwell, 1);
  INSERT INTO book_categories (book_id, category_id) VALUES (book_1984, cat_scifi);

  -- Pride and Prejudice
  INSERT INTO books (id, title, publisher_id, description, language, isbn, page_count, published_date, cover_image_url, average_rating, total_reviews, total_sales, is_available)
  VALUES (book_pride, 'Pride and Prejudice', pub_penguin,
    'Pride and Prejudice is a romantic novel of manners written by Jane Austen, published in 1813. The story follows the character development of Elizabeth Bennet, the dynamic protagonist of the book.',
    'English', '9780141439518', 432, '1813-01-28', 'https://covers.openlibrary.org/b/isbn/9780141439518-L.jpg',
    4.5, 22100, 42000, true);
  INSERT INTO book_formats (id, book_id, format_type, price) VALUES (gen_random_uuid(), book_pride, 'PAPERBACK', 7.99), (gen_random_uuid(), book_pride, 'EBOOK', 2.99);
  INSERT INTO book_authors (book_id, author_id, sort_order) VALUES (book_pride, auth_austen, 1);
  INSERT INTO book_categories (book_id, category_id) VALUES (book_pride, cat_romance);

  -- The Shining
  INSERT INTO books (id, title, publisher_id, description, language, isbn, page_count, published_date, cover_image_url, average_rating, total_reviews, total_sales, is_available)
  VALUES (book_shining, 'The Shining', pub_simon,
    'Jack Torrance''s new job at the Overlook Hotel is the perfect chance for a fresh start. As the off-season caretaker at the atmospheric old hotel, he''ll have plenty of time to spend reconnecting with his family.',
    'English', '9780307743657', 659, '1977-01-28', 'https://covers.openlibrary.org/b/isbn/9780307743657-L.jpg',
    4.6, 11300, 18700, true);
  INSERT INTO book_formats (id, book_id, format_type, price) VALUES (gen_random_uuid(), book_shining, 'PAPERBACK', 11.99), (gen_random_uuid(), book_shining, 'EBOOK', 7.99), (gen_random_uuid(), book_shining, 'AUDIOBOOK', 16.99);
  INSERT INTO book_authors (book_id, author_id, sort_order) VALUES (book_shining, auth_king, 1);
  INSERT INTO book_categories (book_id, category_id) VALUES (book_shining, cat_mystery);

  -- Sapiens
  INSERT INTO books (id, title, publisher_id, description, language, isbn, page_count, published_date, cover_image_url, average_rating, total_reviews, total_sales, is_available)
  VALUES (book_sapiens, 'Sapiens: A Brief History of Humankind', pub_harper,
    'From a renowned historian comes a groundbreaking narrative of humanity''s creation and evolution—a #1 international bestseller that explores the ways in which biology and history have defined us.',
    'English', '9780062316097', 464, '2011-01-01', 'https://covers.openlibrary.org/b/isbn/9780062316097-L.jpg',
    4.5, 32100, 72000, true);
  INSERT INTO book_formats (id, book_id, format_type, price) VALUES (gen_random_uuid(), book_sapiens, 'PAPERBACK', 14.99), (gen_random_uuid(), book_sapiens, 'EBOOK', 9.99), (gen_random_uuid(), book_sapiens, 'HARDCOVER', 27.99), (gen_random_uuid(), book_sapiens, 'AUDIOBOOK', 18.99);
  INSERT INTO book_authors (book_id, author_id, sort_order) VALUES (book_sapiens, auth_harari, 1);
  INSERT INTO book_categories (book_id, category_id) VALUES (book_sapiens, cat_science), (book_sapiens, cat_bio);

  -- Americanah
  INSERT INTO books (id, title, publisher_id, description, language, isbn, page_count, published_date, cover_image_url, average_rating, total_reviews, total_sales, is_available)
  VALUES (book_americanah, 'Americanah', pub_penguin,
    'A powerful, tender story of race and identity, Americanah follows a young Nigerian woman who comes to the United States to attend Princeton University, and the challenges she faces navigating American life.',
    'English', '9780307455925', 477, '2013-05-14', 'https://covers.openlibrary.org/b/isbn/9780307455925-L.jpg',
    4.4, 7800, 11200, true);
  INSERT INTO book_formats (id, book_id, format_type, price) VALUES (gen_random_uuid(), book_americanah, 'PAPERBACK', 13.99), (gen_random_uuid(), book_americanah, 'EBOOK', 8.99);
  INSERT INTO book_authors (book_id, author_id, sort_order) VALUES (book_americanah, auth_adichie, 1);
  INSERT INTO book_categories (book_id, category_id) VALUES (book_americanah, cat_romance);

  -- The Alchemist
  INSERT INTO books (id, title, publisher_id, description, language, isbn, page_count, published_date, cover_image_url, average_rating, total_reviews, total_sales, is_available)
  VALUES (book_alchemist, 'The Alchemist', pub_harper,
    'Paulo Coelho''s masterpiece tells the mystical story of Santiago, an Andalusian shepherd boy who yearns to travel in search of a worldly treasure as extravagant as any ever found.',
    'English', '9780061122415', 197, '1988-01-01', 'https://covers.openlibrary.org/b/isbn/9780061122415-L.jpg',
    4.3, 41200, 89000, true);
  INSERT INTO book_formats (id, book_id, format_type, price) VALUES (gen_random_uuid(), book_alchemist, 'PAPERBACK', 10.99), (gen_random_uuid(), book_alchemist, 'EBOOK', 5.99), (gen_random_uuid(), book_alchemist, 'AUDIOBOOK', 13.99);
  INSERT INTO book_authors (book_id, author_id, sort_order) VALUES (book_alchemist, auth_coelho, 1);
  INSERT INTO book_categories (book_id, category_id) VALUES (book_alchemist, cat_selfhelp);

  -- Outliers
  INSERT INTO books (id, title, publisher_id, description, language, isbn, page_count, published_date, cover_image_url, average_rating, total_reviews, total_sales, is_available)
  VALUES (book_outliers, 'Outliers: The Story of Success', pub_simon,
    'In this stunning new book, Malcolm Gladwell takes us on an intellectual journey through the world of "outliers"—the best and the brightest, the most famous and the most successful.',
    'English', '9780316017930', 320, '2008-11-18', 'https://covers.openlibrary.org/b/isbn/9780316017930-L.jpg',
    4.2, 19800, 36000, true);
  INSERT INTO book_formats (id, book_id, format_type, price) VALUES (gen_random_uuid(), book_outliers, 'PAPERBACK', 13.99), (gen_random_uuid(), book_outliers, 'EBOOK', 8.99), (gen_random_uuid(), book_outliers, 'HARDCOVER', 25.99);
  INSERT INTO book_authors (book_id, author_id, sort_order) VALUES (book_outliers, auth_gladwell, 1);
  INSERT INTO book_categories (book_id, category_id) VALUES (book_outliers, cat_biz), (book_outliers, cat_selfhelp);

END $$;
