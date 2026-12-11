package org.jetbrains.amper.ktor

data class ClassSession(
    val id: String, 
    val moduleCode: String, 
    val date: String,
    val startTime : String,
    val endTime: String,
    val location: String,
    val recurring: Boolean = true,
    val lecturer: String = "",
    val notes: String = "",
    var slides: String = "",
    var worksheets: String = ""
)

val sessions = mutableListOf(
    ClassSession(
        id= "comp2870-tut",
        moduleCode= "COMP 2870 Tutorial",
        date= "2026-12-10",
        startTime= "10:00",
        endTime= "11:00",
        location= "Baines Wing SR (2.06)",
        lecturer= "Dr Natasha Chisvo",
        slides = "Test slide notes"
    ),
    ClassSession(
        id = "maths-lunch",
        moduleCode = "COMP Level 2 Students - Maths Lunch",
        date = "2026-12-10",
        startTime = "13:00",
        endTime = "14:00",
        location = "William Bragg SR (GR.18)",
        lecturer = "Dr Bhavya Trivedi"
    ),
    ClassSession(
        id = "comp2860-lec",
        moduleCode = "COMP 2860 Lecture",
        date = "2026-12-10",
        startTime = "14:00",
        endTime = "16:00",
        location = "Chemistry LT A (2.15)",
        lecturer = "Dr Aaisha Zuberi"
    )
)
