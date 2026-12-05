# Mera English AI — Structured Coaching Curriculum

## Product standard

The app should feel like a guided coaching institute, not a random collection of buttons or quizzes. A learner must always know:
1. What course and level they are enrolled in.
2. Which chapter they should study next.
3. What they are expected to learn.
4. Whether they understood the lesson.
5. What to revise after an incorrect answer.

Every lesson follows the same teaching cycle:

**Learn → See examples → Listen → Practise → Check understanding → Review mistakes → Mark progress**

## 1. Spoken English programme

Four progressive CEFR-inspired learning stages. These are learning levels, not an official certification.

| Level | Learner outcome | Five modules |
|---|---|---|
| A1 Beginner | Introduce oneself and use simple everyday sentences | Greetings & introductions; people and family; numbers, time & routine; food, shopping & places; basic sentence building |
| A2 Elementary | Handle common daily conversations | Home and neighbourhood; travel and directions; shopping and services; health and appointments; past and future plans |
| B1 Intermediate | Speak independently in familiar situations | Study and work; meetings and phone calls; describing experiences; opinions and reasons; problem-solving conversations |
| B2 Upper-intermediate | Communicate clearly and confidently in longer conversations | Presentations; discussions and debate; interviews and negotiation; explaining complex ideas; fluent real-world communication |

### Content target

- 100 guided learning activities per level (400 total).
- Five modules per level, with 20 activities per module.
- Each activity must include: learning objective, short Hindi explanation, English examples, Hindi meaning, listen button, speaking task, one comprehension check, and a review prompt.
- Do not count a plain sentence list as a complete lesson. Activities must progressively teach a skill.
- Include pronunciation and listening practice where the device supports it. Clearly label device text-to-speech as generated speech, not a human teacher recording.
- Speech recognition scores should be described as approximate pronunciation practice, not a perfect accent or fluency judgement.

## 2. Competitive-exam preparation

Initial general-preparation track: 4 subjects × 100 reviewed questions = 400 questions.

| Subject | Five chapter groups |
|---|---|
| English Language | Grammar; vocabulary; sentence correction; comprehension; cloze test and usage |
| Reasoning | Number/letter series; analogy and classification; coding-decoding; direction and relations; logical puzzles |
| Quantitative Aptitude | Number system; percentage and ratio; average and profit/loss; time, work and speed; data interpretation |
| General Awareness | Indian history; geography; Constitution and polity; general science; static general knowledge |

Each subject begins with 20 questions per chapter group. Every question requires:
- One unambiguous stem and exactly one correct answer.
- Three or four plausible options.
- Correct-answer index validated against the options.
- A concise Hindi explanation showing the reasoning or calculation.
- Topic tag and difficulty label (easy, medium, hard).
- A review flag for questions that may become outdated.

The 400-question set is a foundation, not a promise of complete preparation for every SSC, Banking, Railway, Police, UPSC or state examination. Each target exam needs its own syllabus mapping, weightage, and updated current-affairs material.

## 3. Student experience and progress

The learning flow should provide:
- A course home screen with enrolled path, next lesson, and completion percentage.
- Chapter screens with lesson objectives and estimated study time.
- Practice mode with immediate explanation after answering.
- Timed mock tests with score, accuracy, time taken, and subject-wise result.
- A wrong-answer notebook and retry test.
- Revision reminders and a simple weekly study plan.
- Progress saved locally first; account/cloud sync can be added after privacy and backend design are ready.

## 4. Quality and release gates

Before calling a course ready for paid learners:
1. Validate every answer key and explanation.
2. Check grammar, spelling, Hindi translations, and difficulty progression.
3. Remove duplicate or near-duplicate questions.
4. Test every button and navigation path on an Android device.
5. Confirm microphone permission, speech recognition, and text-to-speech separately.
6. Test progress persistence after closing and reopening the app.
7. Test offline lessons independently from internet-required AI features.
8. Clearly disclose which AI, avatar, and cloud features require internet and may incur operating costs.

## 5. Subscription principle

Do not charge learners merely for unlocking a large question count. A paid plan should only be introduced after the app reliably delivers structured lessons, explanations, progress tracking, revision, and useful speaking feedback. Keep a meaningful free sample so learners can judge the teaching quality before paying.

## 6. Implementation sequence

1. Build the course and chapter navigation without breaking the current speaking practice.
2. Add structured lesson content and learner progress tracking.
3. Expand exam question banks chapter by chapter and add answer validation.
4. Improve mock-test review and weak-topic recommendations.
5. Complete real-device testing and only then prepare subscription and Play Store release.
