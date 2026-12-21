// class to store details of one book
class Book(val id: Int, val title: String, val author: String, var isIssued: Boolean, val genre: String?)

// split a line by spaces and skip empty parts from extra spaces
fun splitLine(line: String): MutableList<String> {
    val raw = line.trim().split(" ")
    val parts = mutableListOf<String>()
    for (item in raw) {
        if (item != "") {
            parts.add(item)
        }
    }
    return parts
}

// find a book by its id, returns null if not found
fun findBookById(books: MutableList<Book>, id: Int): Book? {
    for (book in books) {
        if (book.id == id) {
            return book
        }
    }
    return null
}

// search books whose title contains the word, ignoring upper/lower case
fun searchBooks(books: MutableList<Book>, word: String): MutableList<Book> {
    val result = mutableListOf<Book>()
    val searchWord = word.uppercase()
    for (book in books) {
        if (book.title.uppercase().contains(searchWord)) {
            result.add(book)
        }
    }
    return result
}

// count how many books are currently issued
fun countIssued(books: MutableList<Book>): Int {
    var count = 0
    for (book in books) {
        if (book.isIssued) {
            count = count + 1
        }
    }
    return count
}

// return only available books
fun getAvailable(books: MutableList<Book>): List<Book> {
    // filter goes through all books and keeps only the ones that are not issued
    return books.filter { !it.isIssued }
}

// return a list of all book titles
fun getTitles(books: MutableList<Book>): List<String> {
    // map goes through all books and takes only the title from each book
    return books.map { it.title }
}

// read and check the book id for ISSUE, RETURN, and DETAILS
fun readBookId(parts: MutableList<String>, command: String): Int? {
    if (parts.size < 2) {
        println("Please enter a book id. Example: $command 1")
        return null
    }
    // toIntOrNull gives null if the text is not a number
    val id = parts[1].toIntOrNull()
    if (id == null) {
        println("Invalid id. Please enter a number.")
    }
    return id
}

// print one book in the format: Title (Genre) - Status
fun printBook(book: Book) {
    val genreText = book.genre ?: "General"
    val status = if (book.isIssued) "Issued" else "Available"
    println("${book.title} ($genreText) - $status")
}

// print the list of all commands
fun printHelp() {
    println("Available Commands:")
    println("ISSUE <id>     - Issue a book")
    println("RETURN <id>    - Return a book")
    println("DETAILS <id>   - View full details of a book")
    println("SEARCH <word>  - Search books by title")
    println("SHOW           - Display all books")
    println("ISSUED         - Display issued books")
    println("AVAILABLE      - Display available books")
    println("TITLES         - Display all book titles")
    println("COUNT          - Display total issued books")
    println("HELP           - Show this help menu")
    println("EXIT           - Exit the program")
}

fun main() {
    val books = mutableListOf<Book>()

    // read the number of books
    val firstLine = readLine()
    if (firstLine == null) {
        return
    }
    val n = firstLine.trim().toIntOrNull()
    if (n == null || n < 0) {
        println("Invalid number of books.")
        return
    }

    // read book details and store them in the list
    for (i in 1..n) {
        val line = readLine()
        if (line == null) {
            break
        }
        val parts = splitLine(line)
        if (parts.size < 5) {
            println("Skipping invalid book line.")
            continue
        }
        val id = parts[0].toIntOrNull()
        if (id == null) {
            println("Skipping book with invalid id: ${parts[0]}")
            continue
        }
        if (findBookById(books, id) != null) {
            println("Warning: Duplicate book id $id, skipping ${parts[1]}")
            continue
        }
        val title = parts[1]
        val author = parts[2]
        val isIssued = parts[3].toBoolean()
        val genre: String? = if (parts[4].uppercase() == "NULL") null else parts[4]
        books.add(Book(id, title, author, isIssued, genre))
    }

    // keep reading commands until the user types EXIT
    var running = true
    while (running) {
        val line = readLine()
        if (line == null) {
            break
        }
        val parts = splitLine(line)
        if (parts.size == 0) {
            continue
        }
        val command = parts[0].uppercase()

        when (command) {
            // issue a book using its id
            "ISSUE" -> {
                val id = readBookId(parts, "ISSUE")
                if (id != null) {
                    val book = findBookById(books, id)
                    if (book == null) {
                        println("Book not found")
                    } else if (book.isIssued) {
                        println("Book is already issued: ${book.title}")
                    } else {
                        book.isIssued = true
                        println("Book issued: ${book.title}")
                    }
                }
            }
            // return an issued book using its id
            "RETURN" -> {
                val id = readBookId(parts, "RETURN")
                if (id != null) {
                    val book = findBookById(books, id)
                    if (book == null) {
                        println("Book not found")
                    } else if (!book.isIssued) {
                        println("Book is not issued: ${book.title}")
                    } else {
                        book.isIssued = false
                        println("Book returned: ${book.title}")
                    }
                }
            }
            // print full details of one book
            "DETAILS" -> {
                val id = readBookId(parts, "DETAILS")
                if (id != null) {
                    val book = findBookById(books, id)
                    if (book == null) {
                        println("Book not found")
                    } else {
                        val genreText = book.genre ?: "General"
                        val status = if (book.isIssued) "Issued" else "Available"
                        println("ID: ${book.id}")
                        println("Title: ${book.title}")
                        println("Author: ${book.author}")
                        println("Genre: $genreText")
                        println("Status: $status")
                    }
                }
            }
            // search books by a word in the title
            "SEARCH" -> {
                if (parts.size < 2) {
                    println("Please enter a search word. Example: SEARCH Kotlin")
                } else {
                    val found = searchBooks(books, parts[1])
                    println("Search Results:")
                    if (found.size == 0) {
                        println("No matching books found")
                    } else {
                        for (book in found) {
                            printBook(book)
                        }
                    }
                }
            }
            // display all books in the library
            "SHOW" -> {
                if (books.size == 0) {
                    println("No books in the library")
                } else {
                    println("All Books:")
                    for (book in books) {
                        printBook(book)
                    }
                }
            }
            // display only issued books
            "ISSUED" -> {
                println("Issued Books:")
                var count = 0
                for (book in books) {
                    if (book.isIssued) {
                        println(book.title)
                        count = count + 1
                    }
                }
                if (count == 0) {
                    println("None")
                }
            }
            // display available books using getAvailable()
            "AVAILABLE" -> {
                println("Available Books:")
                val available = getAvailable(books)
                if (available.size == 0) {
                    println("None")
                } else {
                    for (book in available) {
                        println(book.title)
                    }
                }
            }
            // display all book titles using getTitles()
            "TITLES" -> {
                println("All Titles:")
                println(getTitles(books))
            }
            // display total number of issued books
            "COUNT" -> println("Total Issued: ${countIssued(books)}")
            // show help menu
            "HELP" -> printHelp()
            // stop the loop and exit
            "EXIT" -> running = false
            // handle unknown command
            else -> println("Invalid command. Type HELP to see all commands.")
        }
    }
}