db = db.getSiblingDB('document_db');

db.createCollection('documents');

// Create index on category for faster queries
db.documents.createIndex({ category: 1 });

print('Initialized document_db with documents collection');
