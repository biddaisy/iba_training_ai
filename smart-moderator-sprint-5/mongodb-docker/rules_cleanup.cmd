docker exec -i mongodb mongosh "mongodb://root:example123@localhost:27017/moderator_db?authSource=admin" --eval "db.evaluation_rules.deleteMany({})"
