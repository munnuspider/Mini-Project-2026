package org.jetbrains.amper.ktor

import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.http.content.*
import io.ktor.server.request.*
import io.ktor.server.pebble.*
import io.ktor.http.content.*
import io.ktor.utils.io.*
import io.ktor.utils.io.core.*

fun Application.configureRouting() {
    routing {
        staticResources("/", "static")
        get("/day") {
            val date = call.request.queryParameters["date"] ?: java.time.LocalDate.now().toString()
            val chosen = java.time.LocalDate.parse(date)
            val todays = sessions
            .filter { if (it.recurring) java.time.LocalDate.parse(it.date).dayOfWeek == chosen.dayOfWeek else it.date == date }
            .sortedBy { it.startTime }
            call.respondTemplate("timetable.peb", mapOf("date" to date, "sessions" to todays))
        }
        get("/") {
            call.respondRedirect("/day")
        }
        post("/add") {
            val form = call.receiveParameters()
            val date = form["date"] ?: return@post call.respondText("Missing date")
            sessions.add(
                ClassSession(
                    id = java.util.UUID.randomUUID().toString(),
                    moduleCode = form["title"] ?: "Event",
                    date = date,
                    startTime = form["start"] ?: "",
                    endTime = form["end"] ?: "",
                    location = form["location"] ?: "",
                    recurring = false,
                    notes = form["notes"] ?: ""
                )
            )
            call.respondRedirect("/day?date=$date")
        }
        post("/delete") {
            val form = call.receiveParameters()
            val id = form["id"]
            val date = form["date"] ?: java.time.LocalDate.now().toString()
            sessions.removeIf { it.id == id && !it.recurring }
            call.respondRedirect("/day?date=$date")
        }
        get("/class/{id}") {
            val id = call.parameters["id"]
            val session = sessions.find { it.id == id }
            if (session == null) {
                call.respondText("Class not found", status = io.ktor.http.HttpStatusCode.NotFound)
            } else {
                call.respondTemplate("class.peb", mapOf("session" to session))
            }
        }
        post("/class/{id}/upload") {
            val id = call.parameters["id"]
            val session = sessions.find { it.id == id } ?: return@post call.respondText("Class not found", status = io.ktor.http.HttpStatusCode.NotFound)
            var kind = ""
            var text = ""
            call.receiveMultipart().forEachPart { part ->
                when (part) {
                    is PartData.FormItem -> if (part.name == "kind") kind = part.value
                    is PartData.FileItem -> if (!part.originalFileName.isNullOrBlank()) {
                        text = part.provider().readRemaining().readText()
                    }
                    else -> {}
                }
                part.dispose()
            }

            when (kind) {
                "slides" -> session.slides = text
                "worksheets" -> session.worksheets = text
            }
            call.respondRedirect("/class/$id")
        }
    }
}
