import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.time.*;
import java.util.*;

public class StudyManager extends JFrame {

    private DefaultListModel<String> planModel = new DefaultListModel<>();
    private DefaultListModel<String> doneModel = new DefaultListModel<>();
    private java.util.List<ExamEvent> examEvents = new ArrayList<>();

    private JList<String> planList = new JList<>(planModel);
    private JList<String> doneList = new JList<>(doneModel);

    private javax.swing.Timer alarmTimer;
    private File saveFile = new File("study_data.txt");

    private JLabel achievementLabel;

    public StudyManager() {
        setTitle("Study Manager");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        Color bg = new Color(240, 245, 255);
        Color panelColor = new Color(220, 230, 250);

        JPanel mainPanel = new JPanel(new GridLayout(1, 3, 10, 10));
        mainPanel.setBackground(bg);
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel planPanel = new JPanel(new BorderLayout());
        planPanel.setBackground(panelColor);
        planPanel.setBorder(new TitledBorder("계획"));
        planPanel.add(new JScrollPane(planList), BorderLayout.CENTER);

        JPanel planBtnPanel = new JPanel();
        JButton addPlanBtn = new JButton("추가");
        JButton completePlanBtn = new JButton("완료");
        JButton deletePlanBtn = new JButton("삭제");
        planBtnPanel.add(addPlanBtn);
        planBtnPanel.add(completePlanBtn);
        planBtnPanel.add(deletePlanBtn);
        planPanel.add(planBtnPanel, BorderLayout.SOUTH);

        JPanel donePanel = new JPanel(new BorderLayout());
        donePanel.setBackground(panelColor);
        donePanel.setBorder(new TitledBorder("완료된 계획"));
        donePanel.add(new JScrollPane(doneList), BorderLayout.CENTER);

        JPanel doneBtnPanel = new JPanel();
        JButton deleteDoneBtn = new JButton("삭제");
        doneBtnPanel.add(deleteDoneBtn);
        donePanel.add(doneBtnPanel, BorderLayout.SOUTH);

        JPanel examPanel = new JPanel(new BorderLayout());
        examPanel.setBackground(panelColor);
        examPanel.setBorder(new TitledBorder("시험 일정"));

        DefaultListModel<String> examModel = new DefaultListModel<>();
        JList<String> examList = new JList<>(examModel);
        JButton addExamBtn = new JButton("시험 추가");
        JButton deleteExamBtn = new JButton("삭제");

        JPanel examBtnPanel = new JPanel();
        examBtnPanel.add(addExamBtn);
        examBtnPanel.add(deleteExamBtn);
        examPanel.add(new JScrollPane(examList), BorderLayout.CENTER);
        examPanel.add(examBtnPanel, BorderLayout.SOUTH);

        mainPanel.add(planPanel);
        mainPanel.add(donePanel);
        mainPanel.add(examPanel);
        add(mainPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel();
        bottomPanel.setBackground(new Color(200, 220, 255));
        achievementLabel = new JLabel("총 완료: 0 / 0 (0%)", SwingConstants.CENTER);
        achievementLabel.setFont(new Font("Arial", Font.BOLD, 22));
        bottomPanel.add(achievementLabel);
        add(bottomPanel, BorderLayout.SOUTH);

        loadData(examModel);
        updateAchievement();

        addPlanBtn.addActionListener(e -> {
            String txt = JOptionPane.showInputDialog(this, "계획 내용?");
            if (txt != null && !txt.trim().isEmpty()) {
                planModel.addElement(txt);
                updateAchievement();
                saveData(examModel);
            }
        });

        completePlanBtn.addActionListener(e -> {
            int idx = planList.getSelectedIndex();
            if (idx >= 0) {
                String done = planModel.get(idx);
                planModel.remove(idx);
                doneModel.addElement(LocalDate.now() + " - " + done);
                updateAchievement();
                saveData(examModel);
            }
        });

        deletePlanBtn.addActionListener(e -> {
            int idx = planList.getSelectedIndex();
            if (idx >= 0) {
                planModel.remove(idx);
                updateAchievement();
                saveData(examModel);
            }
        });

        deleteDoneBtn.addActionListener(e -> {
            int idx = doneList.getSelectedIndex();
            if (idx >= 0) {
                doneModel.remove(idx);
                updateAchievement();
                saveData(examModel);
            }
        });

        addExamBtn.addActionListener(e -> {
            JTextField dateF = new JTextField("2025-12-01");
            JTextField timeF = new JTextField("10:00");
            JTextField nameF = new JTextField("중간고사");

            JPanel p = new JPanel(new GridLayout(3, 2));
            p.add(new JLabel("날짜 (YYYY-MM-DD):")); p.add(dateF);
            p.add(new JLabel("시간 (HH:MM):")); p.add(timeF);
            p.add(new JLabel("이름:")); p.add(nameF);

            int r = JOptionPane.showConfirmDialog(this, p, "시험 일정 추가", JOptionPane.OK_CANCEL_OPTION);
            if (r == JOptionPane.OK_OPTION) {
                try {
                    LocalDate d = LocalDate.parse(dateF.getText());
                    LocalTime t = LocalTime.parse(timeF.getText());
                    ExamEvent ev = new ExamEvent(nameF.getText(), d, t);
                    examEvents.add(ev);
                    examModel.addElement(ev.toString());
                    saveData(examModel);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "형식 오류");
                }
            }
        });

        deleteExamBtn.addActionListener(e -> {
            int idx = examList.getSelectedIndex();
            if (idx >= 0) {
                examModel.remove(idx);
                examEvents.remove(idx);
                saveData(examModel);
            }
        });

        alarmTimer = new javax.swing.Timer(1000, e -> checkAlarms());
        alarmTimer.start();

        setVisible(true);
    }

    private void updateAchievement() {
        int done = doneModel.size();
        int total = planModel.size() + done;
        int percent = total > 0 ? (int) ((done * 100.0) / total) : 0;
        achievementLabel.setText("총 완료: " + done + " / " + total + " (" + percent + "%)");
    }

    private void checkAlarms() {
        LocalDateTime now = LocalDateTime.now();
        for (ExamEvent ev : examEvents) {
            if (!ev.triggered && now.isAfter(ev.date.atTime(ev.time))) {
                ev.triggered = true;
                JOptionPane.showMessageDialog(this, "오늘 시험: " + ev.name);
            }
        }
    }

    private void saveData(DefaultListModel<String> examModel) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(saveFile))) {
            pw.println("[PLAN]"); for (int i=0;i<planModel.size();i++) pw.println(planModel.get(i));
            pw.println("[DONE]"); for (int i=0;i<doneModel.size();i++) pw.println(doneModel.get(i));
            pw.println("[EXAM]"); for (ExamEvent ev: examEvents) pw.println(ev.saveFormat());
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void loadData(DefaultListModel<String> examModel) {
        if (!saveFile.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(saveFile))) {
            String line, mode="";
            while ((line = br.readLine()) != null) {
                if (line.equals("[PLAN]") || line.equals("[DONE]") || line.equals("[EXAM]")) { mode=line; continue; }
                switch(mode) {
                    case "[PLAN]": planModel.addElement(line); break;
                    case "[DONE]": doneModel.addElement(line); break;
                    case "[EXAM]":
                        ExamEvent ev = ExamEvent.fromSave(line);
                        if(ev!=null){ examEvents.add(ev); examModel.addElement(ev.toString()); }
                        break;
                }
            }
        } catch(Exception e){ e.printStackTrace(); }
    }

    private static class ExamEvent {
        String name; LocalDate date; LocalTime time; boolean triggered;
        ExamEvent(String n, LocalDate d, LocalTime t){ name=n; date=d; time=t; }
        public String toString(){ return date + " " + time + " - " + name; }
        public String saveFormat(){ return name+";"+date+";"+time+";"+triggered; }
        static ExamEvent fromSave(String s){
            try{ String[] a=s.split(";"); ExamEvent ev=new ExamEvent(a[0], LocalDate.parse(a[1]), LocalTime.parse(a[2])); ev.triggered=Boolean.parseBoolean(a[3]); return ev; } catch(Exception e){ return null; }
        }
    }

    public static void main(String[] args){ new StudyManager2(); }
}