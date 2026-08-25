package service;

import dao.StaffDAO;
import model.Staff;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.SQLException;

public class AuthService {
    private final StaffDAO staffDAO = new StaffDAO();

    /** Returns the matching staff member, or null if the PIN matches no one. */
    public Staff authenticate(String enteredPin) throws SQLException {
        for (Staff s : staffDAO.findAllActive()) {
            if (BCrypt.checkpw(enteredPin, s.getPinHash())) {
                return s;
            }
        }
        return null;
    }

    public Staff registerStaff(String name, String pin, String role) throws SQLException {
        String hash = BCrypt.hashpw(pin, BCrypt.gensalt());
        Staff s = new Staff(null, name, hash, role, true);
        staffDAO.save(s);
        return s;
    }
}