package com.pixel.callreminderprototype.domain.model

import kotlin.random.Random

object MotivationQuotes {
    val items: List<MotivationQuote> = listOf(
        MotivationQuote("Start where you are. Use what you have. Do what you can.", "Arthur Ashe"),
        MotivationQuote("Action is the foundational key to all success.", "Pablo Picasso"),
        MotivationQuote("Focus on being productive instead of busy.", "Tim Ferriss"),
        MotivationQuote("You do not have to see the whole staircase, just take the first step.", "Martin Luther King Jr."),
        MotivationQuote("Discipline is choosing between what you want now and what you want most.", "Abraham Lincoln"),
        MotivationQuote("Small daily improvements over time lead to stunning results.", "Robin Sharma"),
        MotivationQuote("Well done is better than well said.", "Benjamin Franklin"),
        MotivationQuote("Either you run the day, or the day runs you.", "Jim Rohn"),
        MotivationQuote("Don't watch the clock; do what it does. Keep going.", "Sam Levenson"),
        MotivationQuote("Success is the sum of small efforts, repeated day in and day out.", "Robert Collier"),
        MotivationQuote("The secret of getting ahead is getting started.", "Mark Twain"),
        MotivationQuote("It always seems impossible until it is done.", "Nelson Mandela"),
        MotivationQuote("Do something today that your future self will thank you for.", "Sean Patrick Flanery"),
        MotivationQuote("Quality is not an act, it is a habit.", "Aristotle"),
        MotivationQuote("Believe you can and you're halfway there.", "Theodore Roosevelt"),
        MotivationQuote("The way to get started is to quit talking and begin doing.", "Walt Disney"),
        MotivationQuote("Little by little, one travels far.", "J.R.R. Tolkien"),
        MotivationQuote("Done is better than perfect.", "Sheryl Sandberg"),
        MotivationQuote("Make each day your masterpiece.", "John Wooden"),
        MotivationQuote("The future depends on what you do today.", "Mahatma Gandhi"),
        MotivationQuote("Slow progress is still progress.", "Maya Angelou"),
        MotivationQuote("Don't count the days, make the days count.", "Muhammad Ali"),
        MotivationQuote("It does not matter how slowly you go as long as you do not stop.", "Confucius"),
        MotivationQuote("We are what we repeatedly do. Excellence, then, is not an act, but a habit.", "Will Durant"),
        MotivationQuote("Your habits shape your future far more than your intentions.", "James Clear"),
        MotivationQuote("You do not rise to the level of your goals. You fall to the level of your systems.", "James Clear"),
    )

    fun pickNextIndex(excludeIndex: Int = -1): Int {
        if (items.size <= 1) return 0
        var next = Random.nextInt(items.size - if (excludeIndex >= 0) 1 else 0)
        if (excludeIndex >= 0 && next >= excludeIndex) {
            next = (next + 1) % items.size
        }
        return next
    }
}
