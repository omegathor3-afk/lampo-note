INSERT INTO notes (title, content, listId, isLocked, createdAt, updatedAt, readingProgress, mood, pageThemeId, stickersJson, pageAppearanceJson, writingType, hasChapters, chaptersJson, writingMetadataJson, tagsJson)
VALUES ('في المقهى القديم',
'في المقهى القديم كانت النافذة تطل على شارع لا يعرف الاسم.
كتبت أول سطر عن البحر، ثم محوته، ثم كتبته من جديد.
قال لي صديقي إن الكلمات تحتاج وقتا، فتركت الورقة على الطاولة حتى أذن العصر.',
1, 0, CAST(strftime('%s','now') AS INTEGER)*1000, CAST(strftime('%s','now') AS INTEGER)*1000, 0, 'Deep Calm', 'classic', '[]', '{}', 'POETRY', 0, '[]', '{}', '[]');
