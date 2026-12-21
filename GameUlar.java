
package gameular;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;

public class GameUlar extends JPanel implements ActionListener {

    private final int LEBAR = 600;
    private final int TINGGI = 500;
    private final int UKURAN = 20;

    private final int KOLOM = LEBAR / UKURAN;
    private final int BARIS = TINGGI / UKURAN;

    private ArrayList<Point> ular;
    private Point makanan;

    private int arah = 1;
    private int skor = 0;

    private boolean gameOver = false;

    private Random random = new Random();
    private Timer timer;

    public GameUlar() {

        setPreferredSize(new Dimension(LEBAR, TINGGI));
        setBackground(Color.BLACK);
        setFocusable(true);

        aturTombol();
        mulaiGame();

        timer = new Timer(120, this);
        timer.start();
    }

    // Memulai permainan
    private void mulaiGame() {

        ular = new ArrayList<>();

        int tengahX = KOLOM / 2;
        int tengahY = BARIS / 2;

        for (int i = 0; i < 5; i++) {
            ular.add(new Point(tengahX - i, tengahY));
        }

        arah = 1;
        skor = 0;
        gameOver = false;

        buatMakanan();
        repaint();
    }

    // Mengatur tombol keyboard
    private void aturTombol() {

        tombol(KeyEvent.VK_UP, "ATAS", 0);
        tombol(KeyEvent.VK_RIGHT, "KANAN", 1);
        tombol(KeyEvent.VK_DOWN, "BAWAH", 2);
        tombol(KeyEvent.VK_LEFT, "KIRI", 3);

        tombol(KeyEvent.VK_W, "W", 0);
        tombol(KeyEvent.VK_D, "D", 1);
        tombol(KeyEvent.VK_S, "S", 2);
        tombol(KeyEvent.VK_A, "A", 3);

        getInputMap(WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "ULANG");

        getActionMap().put("ULANG", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (gameOver) {
                    mulaiGame();
                    timer.start();
                }
            }
        });
    }

    private void tombol(int kode, String nama, int arahBaru) {

        getInputMap(WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(kode, 0), nama);

        getActionMap().put(nama, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {

                if (!gameOver && (arah + 2) % 4 != arahBaru) {
                    arah = arahBaru;
                }
            }
        });
    }

    // Membuat makanan secara acak
    private void buatMakanan() {

        boolean bertabrakan;

        do {
            makanan = new Point(
                    random.nextInt(KOLOM),
                    random.nextInt(BARIS)
            );

            bertabrakan = ular.contains(makanan);

        } while (bertabrakan);
    }

    // Menggerakkan ular
    private void gerakkanUlar() {

        Point kepala = new Point(ular.get(0));

        switch (arah) {

            case 0:
                kepala.y--;
                break;

            case 1:
                kepala.x++;
                break;

            case 2:
                kepala.y++;
                break;

            case 3:
                kepala.x--;
                break;
        }

        // Ular bisa menembus dinding
        kepala.x = Math.floorMod(kepala.x, KOLOM);
        kepala.y = Math.floorMod(kepala.y, BARIS);

        boolean makan = kepala.equals(makanan);

        // Memeriksa tabrakan dengan tubuh sendiri
        if (ular.contains(kepala)) {

            Point ekor = ular.get(ular.size() - 1);

            if (makan || !kepala.equals(ekor)) {
                gameOver = true;
                timer.stop();
                return;
            }
        }

        // Jika tidak makan, ekor bergerak maju
        if (!makan) {
            ular.remove(ular.size() - 1);
        }

        ular.add(0, kepala);

        // Jika memakan makanan
        if (makan) {
            skor += 10;
            buatMakanan();
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        if (!gameOver) {
            gerakkanUlar();
        }

        repaint();
    }

    // Menggambar tampilan game
    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;

        // Menampilkan skor
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Arial", Font.BOLD, 20));
        g2.drawString("SKOR: " + skor, 15, 25);

        // Menggambar makanan
        g2.setColor(Color.RED);

        g2.fillOval(
                makanan.x * UKURAN,
                makanan.y * UKURAN,
                UKURAN,
                UKURAN
        );

        // Menggambar ular
        for (int i = 0; i < ular.size(); i++) {

            if (i == 0) {
                g2.setColor(Color.GREEN);
            } else {
                g2.setColor(new Color(0, 150, 0));
            }

            Point bagian = ular.get(i);

            g2.fillRoundRect(
                    bagian.x * UKURAN,
                    bagian.y * UKURAN,
                    UKURAN - 2,
                    UKURAN - 2,
                    8,
                    8
            );
        }

        // Tampilan game over
        if (gameOver) {

            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Arial", Font.BOLD, 40));

            String pesan = "GAME OVER";

            FontMetrics fm = g2.getFontMetrics();

            int posisiX = (LEBAR - fm.stringWidth(pesan)) / 2;

            g2.drawString(pesan, posisiX, TINGGI / 2);

            g2.setFont(new Font("Arial", Font.PLAIN, 20));

            String ulang = "Tekan ENTER untuk bermain lagi";

            FontMetrics fm2 = g2.getFontMetrics();

            int posisiUlang =
                    (LEBAR - fm2.stringWidth(ulang)) / 2;

            g2.drawString(ulang, posisiUlang, TINGGI / 2 + 40);
        }
    }

    // Menjalankan aplikasi
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            JFrame frame = new JFrame("Game Ular Java");

            GameUlar game = new GameUlar();

            frame.add(game);
            frame.pack();

            frame.setResizable(false);
            frame.setLocationRelativeTo(null);

            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            frame.setVisible(true);
        });
    }
}
