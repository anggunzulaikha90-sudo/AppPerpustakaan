/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Tampilan;
import java.util.ArrayList;
import java.util.List;
import javax.swing.SwingUtilities;
/**
 *
 * @author ANGGUN Z
 */
public class RefreshManager {
     private static final List<Runnable> daftarRefresh = new ArrayList<>();

    // Mendaftarkan panel
    public static void register(Runnable refresh) {
        if (!daftarRefresh.contains(refresh)) {
            daftarRefresh.add(refresh);
        }
    }

    // Menghapus pendaftaran panel
    public static void unregister(Runnable refresh) {
        daftarRefresh.remove(refresh);
    }

    // Memperbarui semua panel
    public static void refreshAll() {
        Runnable proses = () -> {
            for (Runnable refresh : new ArrayList<>(daftarRefresh)) {
                refresh.run();
            }
        };

        if (SwingUtilities.isEventDispatchThread()) {
            proses.run();
        } else {
            SwingUtilities.invokeLater(proses);
        }
    }

    // Memperbarui panel tertentu
    public static void refresh(Runnable refresh) {
        if (refresh != null) {
            if (SwingUtilities.isEventDispatchThread()) {
                refresh.run();
            } else {
                SwingUtilities.invokeLater(refresh);
            }
        }
    }
}
