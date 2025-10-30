# Interactive Quiz Game

A command-line quiz game with multiple categories, timed questions, and score tracking.

## Features

- **Multiple Categories**: Science, History, Geography, Technology, Sports, Movies, Music, Literature
- **Category Selection**: Choose specific category or play all
- **Timed Questions**: 15-second time limit per question
- **Score Tracking**: 10 points per correct answer
- **High Scores**: Track your best performances
- **Performance Ratings**: Get feedback based on your score
- **Randomized Questions**: Different question order each game
- **Custom Questions**: Add your own questions via JSON file

## Quick Start

### Compile and Run

```bash
cd quiz-game/src
javac QuizGame.java
java QuizGame
```

On first run, a `questions.json` file will be automatically created with 16 sample questions.

## How to Play

1. **Select Category**: Choose from available categories or "All Categories"
2. **Answer Questions**: Type 1-4 for your answer choice
3. **Beat the Clock**: Answer within 15 seconds
4. **Track Progress**: See your score after each question
5. **Get Rating**: Receive performance feedback at the end

## Scoring

- **10 points** per correct answer
- **0 points** for wrong or timed-out answers
- Maximum score: Number of questions × 10

## Performance Ratings

- **90%+**: EXCELLENT! You're a quiz master!
- **70-89%**: GOOD! Well done!
- **50-69%**: FAIR. Keep learning!
- **<50%**: NEEDS IMPROVEMENT. Try again!

## Sample Output

```
=================================
      Interactive Quiz Game
=================================

Loaded 16 questions

--- Select Category ---
1. All Categories
2. Science
3. History
4. Geography
5. Technology

Choose category: 2

--- Quiz Starting! ---
Answer 4 questions
Each question has 15 seconds time limit
Type the number of your answer (1-4)

Press Enter to begin...

==================================================
Question 1 of 4
Category: Science
==================================================

What is the chemical symbol for gold?
1. Go
2. Au
3. Gd
4. Ag

Your answer (1-4): 2
Correct! +10 points
Current Score: 10/10

==================================================
              QUIZ COMPLETE!
==================================================

Final Score: 30/40
Percentage: 75.0%

Answer Pattern:
Q1: ✓  Q2: ✓  Q3: ✗  Q4: ✓

Performance Rating:
GOOD! Well done!
```

## Adding Custom Questions

Edit `questions.json` to add your own questions:

```json
[
  {
    "category": "YourCategory",
    "question": "Your question text?",
    "options": ["Option 1", "Option 2", "Option 3", "Option 4"],
    "correct": "Option 2"
  }
]
```

### Question Format Rules

- **category**: Category name (string)
- **question**: Question text (string)
- **options**: Array of 4 answer choices
- **correct**: Exact text of the correct option (must match one from options)

## Included Categories

The default `questions.json` includes:

1. **Science** (2 questions)
2. **History** (2 questions)
3. **Geography** (2 questions)
4. **Technology** (2 questions)
5. **Sports** (2 questions)
6. **Movies** (2 questions)
7. **Music** (2 questions)
8. **Literature** (2 questions)

## Requirements

- Java 8 or higher

## Game Features

### Timed Challenges
Each question has a 15-second countdown to add excitement and pressure.

### Smart Randomization
Questions are shuffled each game for replayability.

### Visual Feedback
- ✓ for correct answers
- ✗ for incorrect answers
- Clear progress indicators

### High Score Tracking
Top 5 scores are displayed at the end of your session.

## Tips for High Scores

1. Read questions carefully
2. Think before answering
3. Don't waste time on uncertain questions
4. Focus on categories you know well
5. Practice regularly

## Limitations

- High scores reset when program closes
- Questions must follow JSON format exactly
- Maximum 4 options per question

## Future Enhancements

- Persistent high scores
- Multiplayer mode
- Difficulty levels
- Hint system
- Question of the day
- Export statistics
- Web-based interface
