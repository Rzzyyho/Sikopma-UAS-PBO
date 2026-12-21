
package com.sikopma.service;

import java.sql.SQLException;
import java.util.Optional;

import com.sikopma.dao.PetugasDao;
import com.sikopma.model.Petugas;
import com.sikopma.util.PasswordUtil;

public class LoginService {

    private final PetugasDao petugasDao =
            new PetugasDao();

    public Petugas login(String username, String password)
            throws SQLException {

        if (username == null || username.isBlank()
                || password == null || password.isEmpty()) {

            throw new IllegalArgumentException(
                "Username dan password wajib diisi."
            );
        }

        Optional<PetugasDao.Kredensial> hasil =
                petugasDao.cariKredensial(username);

        if (hasil.isEmpty()) {
            return null;
        }

        PetugasDao.Kredensial kredensial = hasil.get();

        boolean valid = PasswordUtil.verifikasi(
            password,
            kredensial.passwordHash()
        );

        if (!valid) {
            return null;
        }

        return kredensial.petugas();
    }
}
