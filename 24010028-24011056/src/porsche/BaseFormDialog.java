package porsche;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public abstract class BaseFormDialog extends JDialog {
    protected JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));

    public BaseFormDialog(JFrame owner, String title) {
        super(owner, title, true);
        setSize(560, 520);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(10,10));
        form.setBorder(BorderFactory.createEmptyBorder(15,15,15,15));
        add(form, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());
        JLabel sample = new JLabel(getSampleText());
        sample.setBorder(BorderFactory.createEmptyBorder(5,10,5,10));
        bottom.add(sample, BorderLayout.NORTH);

        JPanel btns = new JPanel();
        JButton save = new JButton("저장");
        JButton cancel = new JButton("취소");
        save.addActionListener(e -> {
            save.setEnabled(false);
            cancel.setEnabled(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

            SwingWorker<Void, Void> worker = new SwingWorker<>() {
                private Exception error;

                protected Void doInBackground() {
                    try {
                        saveAction();
                    } catch (Exception ex) {
                        error = ex;
                    }
                    return null;
                }

                protected void done() {
                    setCursor(Cursor.getDefaultCursor());
                    save.setEnabled(true);
                    cancel.setEnabled(true);
                    if (error == null) {
                        JOptionPane.showMessageDialog(BaseFormDialog.this, "저장 완료");
                        dispose();
                    } else {
                        JOptionPane.showMessageDialog(BaseFormDialog.this, "저장 실패: " + error.getMessage());
                    }
                }
            };
            worker.execute();
        });
        cancel.addActionListener(e -> dispose());
        btns.add(save); btns.add(cancel);
        bottom.add(btns, BorderLayout.SOUTH);
        add(bottom, BorderLayout.SOUTH);
    }

    protected JTextField addField(String label, String value) {
        JTextField f = new JTextField(value);
        form.add(new JLabel(label));
        form.add(f);
        return f;
    }

    protected abstract void saveAction() throws Exception;
    protected abstract String getSampleText();
}
