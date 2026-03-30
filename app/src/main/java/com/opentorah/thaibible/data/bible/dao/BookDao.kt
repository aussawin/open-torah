package com.opentorah.thaibible.data.bible.dao

import androidx.room.Dao
import androidx.room.Query
import com.opentorah.thaibible.data.bible.entity.Book
import kotlinx.coroutines.flow.Flow

@Dao
interface BookDao {
    @Query("SELECT * FROM OPT_BOOK WHERE BOOK_TYPE = :type ORDER BY BOOK_NO")
    fun getBooksByType(type: String): Flow<List<Book>>

    @Query("SELECT * FROM OPT_BOOK ORDER BY BOOK_NO")
    fun getAllBooks(): Flow<List<Book>>

    @Query("SELECT * FROM OPT_BOOK WHERE BOOK_NO = :bookNo")
    suspend fun getBook(bookNo: Int): Book?
}
