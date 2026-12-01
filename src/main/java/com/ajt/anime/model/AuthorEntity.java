package com.ajt.anime.model;

import jakarta.persistence.*;

@Entity
@Table(name = "authors")
public class AuthorEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "author_id")
    private int authorId;

    @Column(name = "author_name", nullable = false, unique = true)
    private String authorName;

    @Column(name = "studio_or_origin")
    private String studioOrOrigin;

    public AuthorEntity() {
    }

    public int getAuthorId() {
        return authorId;
    }

    public void setAuthorId(int authorId) {
        this.authorId = authorId;
    }

    public String getAuthorName() {
        return authorName;
    }

    public void setAuthorName(String authorName) {
        this.authorName = authorName;
    }

    public String getStudioOrOrigin() {
        return studioOrOrigin;
    }

    public void setStudioOrOrigin(String studioOrOrigin) {
        this.studioOrOrigin = studioOrOrigin;
    }
}