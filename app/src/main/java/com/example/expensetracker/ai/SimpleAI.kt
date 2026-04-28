package com.example.expensetracker.ai


fun getAIReply(userInput: String): String {
    return when {
        userInput.contains("budget", ignoreCase = true) ->
            "Try setting a monthly budget and tracking weekly expenses."

        userInput.contains("saving", ignoreCase = true) ->
            "Saving at least 20% of your income is a good habit."

        userInput.contains("expense", ignoreCase = true) ->
            "Check your highest expense category and reduce it."

        else ->
            "Ask me about budget, savings, or expenses 😊"
    }
}

