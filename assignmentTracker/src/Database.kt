
package com.example
import java.time.LocalDate
import java.sql.DriverManager

object Database {

    private val connection = DriverManager.getConnection("jdbc:sqlite:assignments.db")

    fun createTable() {
        val sql = """
            CREATE TABLE IF NOT EXISTS assignments (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                module TEXT NOT NULL,
                due_date TEXT NOT NULL,
                completed INTEGER NOT NULL DEFAULT 0
            )
        """

        connection.createStatement().use { statement ->
            statement.execute(sql)
        }
    }


    fun addAssignment(assignment: Assignment) {
        val sql = """
            INSERT INTO assignments (title, module, due_date, completed)
            VALUES (?, ?, ?, ?)
        """

        connection.prepareStatement(sql).use { statement ->
            statement.setString(1, assignment.title)
            statement.setString(2, assignment.module)
            statement.setString(3, assignment.dueDate.toString())
            statement.setInt(4, if (assignment.completed) 1 else 0)

            statement.executeUpdate()
        }
    }


        fun getAssignments(): List<Assignment> {
            val assignments = mutableListOf<Assignment>()

            val sql = "SELECT * FROM assignments"

            connection.createStatement().use { statement ->
                val results = statement.executeQuery(sql)

                while (results.next()) {
                    assignments.add(
                        Assignment(
                            id = results.getInt("id"),
                            title = results.getString("title"),
                            module = results.getString("module"),
                            dueDate = LocalDate.parse(results.getString("due_date")),
                            completed = results.getInt("completed") == 1
                        )
                    )
                }
            }

            return assignments
        }


        fun deleteAssignment(id: Int) {
            val sql = "DELETE FROM assignments WHERE id = ?"

            connection.prepareStatement(sql).use { statement ->
                statement.setInt(1, id)
                statement.executeUpdate()
            }
        }




}
