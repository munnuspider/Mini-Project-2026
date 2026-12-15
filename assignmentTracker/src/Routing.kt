package com.example

import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.pebble.*
import io.ktor.server.http.content.*
import io.pebbletemplates.pebble.loader.ClasspathLoader
import io.ktor.server.request.*
import java.time.LocalDate

fun Application.configureRouting() {
    Database.createTable()

    routing {
        staticResources("/", "static")

        get("/") {
            call.respondText("Hello, World!")
        }
        get("/pebble-index") {
            val sampleUser = PebbleUser(1, "John")
            call.respond(PebbleContent("pebble-index.html", mapOf("user" to sampleUser)))
        }
        get("/assignments") {
            val assignments = Database.getAssignments()

            val overdueAssignments = assignments.filter {
                it.dueDate.isBefore(LocalDate.now()) && !it.completed
            }

           call.respond(
                PebbleContent(
                    "assignments.peb",
                    mapOf(
                        "assignments" to assignments,
                        "overdueAssignments" to overdueAssignments
                    )
                )
            )
        }


        post("/assignments/add") {
            val form = call.receiveParameters()

            val title = form["title"]
            val module = form["module"]
            val dueDateText = form["dueDate"]

            if (title != null && module != null && dueDateText != null) {
                val assignment = Assignment(
                    id = 0,
                    title = title,
                    module = module,
                    dueDate = LocalDate.parse(dueDateText)
                )

                Database.addAssignment(assignment)

                call.respondRedirect("/assignments")
            }
        }

        post("/assignments/delete/{id}") {
            val id = call.parameters["id"]?.toIntOrNull()

            if (id != null) {
                Database.deleteAssignment(id)
            }

            call.respondRedirect("/assignments")
        }

    }
}