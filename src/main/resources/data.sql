INSERT INTO movies (title, genre, release_year, director) VALUES
  ('The Shawshank Redemption', 'Drama', 1994, 'Frank Darabont'),
  ('Inception', 'Sci-Fi', 2010, 'Christopher Nolan'),
  ('The Matrix', 'Sci-Fi', 1999, 'Lana Wachowski, Lilly Wachowski');

INSERT INTO ratings (movie_id, reviewer_name, score, comment) VALUES
  (1, 'Alice', 5, 'A timeless masterpiece.'),
  (1, 'Bob', 4, 'Very moving story.'),
  (2, 'Charlie', 5, 'Mind-bending and brilliant.'),
  (3, 'Dana', 4, 'Groundbreaking visuals.');
