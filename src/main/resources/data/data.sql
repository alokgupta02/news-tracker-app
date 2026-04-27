-- Reporters (10 rows)
INSERT INTO reporters (id, name, email, phone, designation, dept_name, created_at, updated_at) VALUES
(1,  'Alice Johnson',   'alice.johnson@newsroom.com',   '555-0101', 'Senior Correspondent',  'Politics Desk',      '2024-01-10 09:00:00', '2024-01-10 09:00:00'),
(2,  'Bob Martinez',    'bob.martinez@newsroom.com',    '555-0102', 'Staff Reporter',        'Business Desk',      '2024-01-11 09:00:00', '2024-01-11 09:00:00'),
(3,  'Clara Singh',     'clara.singh@newsroom.com',     '555-0103', 'Senior Reporter',       'Technology Desk',    '2024-01-12 09:00:00', '2024-01-12 09:00:00'),
(4,  'David Kim',       'david.kim@newsroom.com',       '555-0104', 'Investigative Reporter','Crime Desk',         '2024-01-13 09:00:00', '2024-01-13 09:00:00'),
(5,  'Eva Patel',       'eva.patel@newsroom.com',       '555-0105', 'Sports Correspondent',  'Sports Desk',        '2024-01-14 09:00:00', '2024-01-14 09:00:00'),
(6,  'Frank Lee',       'frank.lee@newsroom.com',       '555-0106', 'Science Writer',        'Science Desk',       '2024-01-15 09:00:00', '2024-01-15 09:00:00'),
(7,  'Grace Okafor',    'grace.okafor@newsroom.com',    '555-0107', 'Health Journalist',     'Health Desk',        '2024-01-16 09:00:00', '2024-01-16 09:00:00'),
(8,  'Henry Cruz',      'henry.cruz@newsroom.com',      '555-0108', 'World Affairs Editor',  'International Desk', '2024-01-17 09:00:00', '2024-01-17 09:00:00'),
(9,  'Iris Nakamura',   'iris.nakamura@newsroom.com',   '555-0109', 'Entertainment Reporter','Entertainment Desk', '2024-01-18 09:00:00', '2024-01-18 09:00:00'),
(10, 'James Okonkwo',   'james.okonkwo@newsroom.com',   '555-0110', 'Environment Journalist','Environment Desk',   '2024-01-19 09:00:00', '2024-01-19 09:00:00');

-- Articles (10 rows)
INSERT INTO articles (id, title, content, source_url, category, status, reporter_id, created_at, updated_at) VALUES
(1,  'Senate Passes Budget Bill',          'The Senate passed a landmark budget bill late Thursday after weeks of heated debate. The bill allocates funds across healthcare, education, and infrastructure.', 'https://news.example.com/senate-budget', 'POLITICS',      'PUBLISHED',    1, '2024-02-01 10:00:00', '2024-02-03 14:00:00'),
(2,  'Stock Markets Hit Record High',      'Global stock markets surged to record highs today driven by strong earnings reports from major tech companies and positive economic indicators.', 'https://news.example.com/markets', 'BUSINESS',      'PUBLISHED',    2, '2024-02-02 11:00:00', '2024-02-04 09:00:00'),
(3,  'AI Breakthrough in Drug Discovery',  'Researchers at a leading tech firm announced a major breakthrough using artificial intelligence to identify potential drug candidates 10x faster than traditional methods.', 'https://news.example.com/ai-drugs', 'TECHNOLOGY',    'UNDER_REVIEW', 3, '2024-02-03 08:30:00', '2024-02-03 08:30:00'),
(4,  'City Crime Rate Drops 15 Percent',   'Local law enforcement reported a 15 percent reduction in violent crime across the metropolitan area, attributing the drop to community outreach programs.', 'https://news.example.com/crime-drop', 'CRIME',         'SUBMITTED',    4, '2024-02-04 07:00:00', '2024-02-04 07:00:00'),
(5,  'National Team Wins Championship',    'The national football team secured the championship title in a thrilling final match, defeating rivals 3-2 in extra time before a packed stadium.', 'https://news.example.com/championship', 'SPORTS',        'PUBLISHED',    5, '2024-02-05 20:00:00', '2024-02-06 08:00:00'),
(6,  'New Climate Study Released',         'A comprehensive new study published in a peer-reviewed journal reveals accelerating ice melt rates in Antarctica, raising sea-level projections for 2100.', 'https://news.example.com/climate', 'ENVIRONMENT',   'UNDER_REVIEW', 6, '2024-02-06 09:00:00', '2024-02-06 09:00:00'),
(7,  'Flu Season Peaks Early This Year',   'Health officials warn that this year flu season has arrived six weeks earlier than average, urging residents to get vaccinated as hospital admissions climb.', 'https://news.example.com/flu-season', 'HEALTH',        'SUBMITTED',    7, '2024-02-07 10:00:00', '2024-02-07 10:00:00'),
(8,  'UN Summit on Food Security Opens',   'World leaders gathered at the United Nations headquarters to open a two-day summit addressing global food security challenges exacerbated by climate change.', 'https://news.example.com/un-summit', 'WORLD',         'DRAFT',        8, '2024-02-08 06:00:00', '2024-02-08 06:00:00'),
(9,  'Box Office Smash Breaks Records',    'The latest superhero blockbuster shattered opening weekend records, grossing over 400 million dollars globally and surpassing studio expectations by 40 percent.', 'https://news.example.com/box-office', 'ENTERTAINMENT', 'REJECTED',     9, '2024-02-09 12:00:00', '2024-02-10 09:00:00'),
(10, 'Solar Panel Costs Fall Sharply',     'The average cost of residential solar panel installation has fallen by 30 percent over the past year, making clean energy accessible to a wider range of homeowners.', 'https://news.example.com/solar-costs', 'SCIENCE',       'DRAFT',        10,'2024-02-10 08:00:00', '2024-02-10 08:00:00');

-- Media Files (10 rows - placeholder storage paths for seed data)
INSERT INTO media_files (id, file_name, file_type, file_size, storage_path, article_id, created_at, updated_at) VALUES
(1,  'senate_vote.jpg',         'JPEG', 204800,   'uploads/articles/1/senate_vote.jpg',         1, '2024-02-01 10:05:00', '2024-02-01 10:05:00'),
(2,  'senate_bill_draft.pdf',   'PDF',  512000,   'uploads/articles/1/senate_bill_draft.pdf',   1, '2024-02-01 10:06:00', '2024-02-01 10:06:00'),
(3,  'market_chart.png',        'PNG',  153600,   'uploads/articles/2/market_chart.png',         2, '2024-02-02 11:05:00', '2024-02-02 11:05:00'),
(4,  'ai_research.pdf',         'PDF',  1048576,  'uploads/articles/3/ai_research.pdf',          3, '2024-02-03 08:35:00', '2024-02-03 08:35:00'),
(5,  'crime_statistics.docx',   'DOCX', 307200,   'uploads/articles/4/crime_statistics.docx',   4, '2024-02-04 07:05:00', '2024-02-04 07:05:00'),
(6,  'championship_goal.jpg',   'JPEG', 409600,   'uploads/articles/5/championship_goal.jpg',   5, '2024-02-05 20:05:00', '2024-02-05 20:05:00'),
(7,  'match_highlights.mp4',    'MP4',  52428800, 'uploads/articles/5/match_highlights.mp4',    5, '2024-02-05 20:10:00', '2024-02-05 20:10:00'),
(8,  'climate_data.pdf',        'PDF',  819200,   'uploads/articles/6/climate_data.pdf',         6, '2024-02-06 09:05:00', '2024-02-06 09:05:00'),
(9,  'flu_report.docx',         'DOCX', 204800,   'uploads/articles/7/flu_report.docx',          7, '2024-02-07 10:05:00', '2024-02-07 10:05:00'),
(10, 'solar_infographic.png',   'PNG',  256000,   'uploads/articles/10/solar_infographic.png',  10, '2024-02-10 08:05:00', '2024-02-10 08:05:00');
