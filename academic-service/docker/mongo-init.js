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

db.students.updateOne(
  { _id: "SV002" },
  {
    $set: {
      fullName: "Tran Van B",
      email: "b@example.edu",
      major: "Information Systems",
      currentSemester: "2026-1"
    }
  },
  { upsert: true }
);

db.students.updateOne(
  { _id: "SV003" },
  {
    $set: {
      fullName: "Le Van C",
      email: "c@example.edu",
      major: "Information Systems",
      currentSemester: "2026-1"
    }
  },
  { upsert: true }
);
