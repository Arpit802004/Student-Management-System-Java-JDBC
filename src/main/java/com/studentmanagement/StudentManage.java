
package com.studentmanagement;

import javax.swing.SwingUtilities;

public class StudentManage {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            LoginGUI login = new LoginGUI();

            login.setVisible(true);

            login.ensureAdminAccount();
        });
    }
}
