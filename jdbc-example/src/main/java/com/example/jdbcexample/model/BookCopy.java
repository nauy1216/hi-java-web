package com.example.jdbcexample.model;

/**
 * 图书副本模型。
 *
 * <p>book 表表示“书目信息”，book_copy 表表示馆里真正的一本实体书。</p>
 */
public class BookCopy {
    private Long id;
    private Long bookId;
    private String copyCode;
    private Long bookshelfId;
    private String status;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getBookId() {
        return bookId;
    }

    public void setBookId(Long bookId) {
        this.bookId = bookId;
    }

    public String getCopyCode() {
        return copyCode;
    }

    public void setCopyCode(String copyCode) {
        this.copyCode = copyCode;
    }

    public Long getBookshelfId() {
        return bookshelfId;
    }

    public void setBookshelfId(Long bookshelfId) {
        this.bookshelfId = bookshelfId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
