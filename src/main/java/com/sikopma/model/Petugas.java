package com.sikopma.model;

public class Petugas {

    private int id;
    private String username;
    private String nama;

    public Petugas() {
    }

    public Petugas(int id, String username, String nama) {
        setId(id);
        setUsername(username);
        setNama(nama);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException(
                "ID petugas tidak valid."
            );
        }
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException(
                "Username wajib diisi."
            );
        }
        this.username = username.trim();
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException(
                "Nama petugas wajib diisi."
            );
        }
        this.nama = nama.trim();
    }
}