db = db.getSiblingDB("academic");
db.students.updateOne(
  { _id: "SV001" },
  {
    $set: {
      fullName: "Nguyen An",
      email: "an@example.edu",
      major: "Information Systems",
      currentSemester: "2026-1"
    }
  },
  { upsert: true }
);
