//제출본
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.*;
import java.util.ArrayList;
//수정!! 이모티콘 사용안됨 (윈도우)
public class StudyManager2 extends JFrame{
    private DefaultListModel<String> listModel;
    private JList<String> planList;
    private JButton addButton;
    private JButton deleteButton;
    private JButton saveButton;
    private JButton completeButton;
    private JButton completedPlansButton;

    public StudyManager2(){
        setTitle("📚(책) 공부 매니저 📚(책)");
        setSize(550, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        Font listFont = new Font("Malgun Gothic", Font.PLAIN, 16);
        Font buttonFont = new Font("Malgun Gothic", Font.PLAIN, 16);

        listModel = new DefaultListModel<>();
        planList = new JList<>(listModel);
        planList.setFont(listFont);

        add(new JScrollPane(planList), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new GridLayout(1, 4, 10, 5));

        addButton = new JButton("계획 추가");
        deleteButton = new JButton("계획 삭제");
        saveButton = new JButton("저장하기");
        completeButton = new JButton("✅(확인)완료 처리");
        completedPlansButton = new JButton("완료된 기록");

        addButton.setFont(buttonFont);
        deleteButton.setFont(buttonFont);
        saveButton.setFont(buttonFont);
        completeButton.setFont(buttonFont);
        completedPlansButton.setFont(buttonFont);

        bottomPanel.add(addButton);
        bottomPanel.add(deleteButton);
        bottomPanel.add(saveButton);
        bottomPanel.add(completeButton);
        bottomPanel.add(completedPlansButton);

        add(bottomPanel, BorderLayout.SOUTH);

        planList.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 1){
                    int index = planList.locationToIndex(e.getPoint());
                    if (index != -1){
                        String item = listModel.getElementAt(index);
                        if (item.startsWith("☐ ")){
                            String newItem = "✅(확인) " + item.substring(2);
                            listModel.setElementAt(newItem, index);
                        }
                        else if (item.startsWith("✅(확인) ")){
                            String newItem = "☐ " + item.substring(2);
                            listModel.setElementAt(newItem, index);
                        }
                    }
                }
            }
        });
        addButton.addActionListener(e ->{
            String newPlan = JOptionPane.showInputDialog(null, "계획을 입력하세요(예: 자바공부 | 기간: 내일까지)");
            if (newPlan != null && !newPlan.trim().isEmpty()){
                listModel.addElement("☐ " + newPlan);
            }
        });
        deleteButton.addActionListener(e ->{
            int selectedIndex = planList.getSelectedIndex();
            if (selectedIndex != -1) {
                listModel.remove(selectedIndex);
            }else{
                JOptionPane.showMessageDialog(null, "삭제할 계획을 선택해주세요!");
            }
        });
        saveButton.addActionListener(e ->{
            boolean hasCompleted = moveCompletedPlansToRecord();
            savePlansToFile();
            if(hasCompleted) {
                JOptionPane.showMessageDialog(null, "✅(확인)완료된 항목은 기록에 남기고, 남은 계획만 plans.txt에 저장했어요.");
            }else{
                JOptionPane.showMessageDialog(null, "남은 계획을 plans.txt에 저장했어요.");
            }
        });
        completeButton.addActionListener(e ->{
            JOptionPane.showMessageDialog(null, "저장하기 버튼을 누르면 체크된 항목이 자동으로 기록되고 사라져요!");
        });
        completedPlansButton.addActionListener(e -> showCompletedPlans());

        loadPlansFromFile();
        setVisible(true);
    }
    private boolean moveCompletedPlansToRecord(){
        ArrayList<String> completedList = new ArrayList<>();

        for (int i = listModel.getSize() - 1; i >= 0; i--){
            String item = listModel.getElementAt(i);
            if (item.startsWith("✅(확인) ")){
                completedList.add(item);
                listModel.remove(i);
            }
        }
        if (completedList.isEmpty()){
            return false;
        }
        for (String plan : completedList){
            saveCompletedPlan(plan);
        }
        return true;
    }
    private void saveCompletedPlan(String completedPlan){
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("complete_plans.txt", true))) {
            writer.write(completedPlan);
            writer.newLine();
        }catch(IOException e){
            JOptionPane.showMessageDialog(null, "ㅇㅁㅇ.. 완료된 계획 저장 중에 오류가 났어요ㅠㅅㅠ");
        }
    }
    private void showCompletedPlans(){
        StringBuilder completedPlans = new StringBuilder("--- ✅(확인) 완료된 계획 기록 목록 ✅(확인) ---\n\n");

        try (BufferedReader reader = new BufferedReader(new FileReader("complete_plans.txt"))) {
            String line;
            while ((line = reader.readLine()) != null){
                completedPlans.append(line).append("\n");
            }
        }catch(IOException e){
            completedPlans.append("아직 완료된 계획이 없거나 파일을 찾을 수 없어요 ㅠㅅㅠ\n");
        }
        JTextArea textArea = new JTextArea(completedPlans.toString());
        textArea.setFont(new Font("Malgun Gothic", Font.PLAIN, 14));
        textArea.setEditable(false);

        JDialog dialog = new JDialog(this, "✅(확인)완료된 계획 기록", true);
        dialog.add(new JScrollPane(textArea));
        dialog.setSize(350, 400);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
    private void savePlansToFile(){
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("plans.txt"))) {
            for (int i = 0; i < listModel.getSize(); i++){
                writer.write(listModel.getElementAt(i));
                writer.newLine();
            }
        }catch(IOException e){
            JOptionPane.showMessageDialog(null, "ㅇㅁㅇ..저장하는 중에 오류가 났어요ㅠㅅㅠ");
        }
    }
    private void loadPlansFromFile(){
        File file = new File("plans.txt");
        if (!file.exists()) return;
        try (BufferedReader reader = new BufferedReader(new FileReader("plans.txt"))) {
            String line;
            while ((line = reader.readLine()) != null){
                listModel.addElement(line);
            }
        }catch(IOException e){
            JOptionPane.showMessageDialog(null, "ㅇㅁㅇ..계획을 불러오는 중에 오류가 났어요ㅠㅅㅠ");
        }
    }
    public static void main(String[] args){
        new StudyManager();
    }
}