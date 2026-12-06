// Legacy reference only; Compose uses AcademicSeedData as the canonical seed source.
// Keep these demo values aligned if this script is intentionally enabled again.
db = db.getSiblingDB("academic");
db.students.updateOne(
  { _id: "SV001" },
  {
    $set: {
      fullName: "Nguyen Van A",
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
