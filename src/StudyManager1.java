//설명본
import javax.swing.*;//GUI 관련 클래스
import java.awt.*;//기본 그래프 관련 클래스
import java.awt.event.MouseAdapter;//MouseAdapter 클래스만 가져옴
import java.awt.event.MouseEvent;//MouseEvent 클래스만 가져옴
import java.io.*;//파일 입출력
import java.util.ArrayList;//여러 개의 데이터를 순서대로 저장하고 관리

public class StudyManager1 extends JFrame {//JFrame은 기본 창임.

    private DefaultListModel<String> listModel; //계획 목록 저장하는 공간
    private JList<String> planList;            //List은 목록, 리스트 형태 데이터
    private JButton addButton;                 //'계획 추가' 버튼
    private JButton deleteButton;              //'계획 삭제' 버튼
    private JButton saveButton;                //'저장하기' 버튼
    private JButton completeButton;            //'완료 처리' 버튼
    private JButton completedPlansButton;      //'완료된 기록' 보기 버튼

    public StudyManager1() {
        setTitle("📚 공부 매니저 📚");
        setSize(550, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());//레이아웃은 간단하게 BorderLayout

        Font listFont = new Font("Malgun Gothic", Font.PLAIN, 16);//목록 글씨 크기
        Font buttonFont = new Font("Malgun Gothic", Font.PLAIN, 16);//버튼 글씨 크기

        listModel = new DefaultListModel<>();//계획 목록 저장하는 공간
        planList = new JList<>(listModel);
        planList.setFont(listFont);

        add(new JScrollPane(planList), BorderLayout.CENTER);//스크롤바 JScrollPane 넣어 가운데 배치

        JPanel bottomPanel = new JPanel();//JPanel 버튼 패널 설정
        bottomPanel.setLayout(new GridLayout(1, 4, 10, 5));//4칸 균등 배치

        addButton = new JButton("계획 추가");
        deleteButton = new JButton("계획 삭제");
        saveButton = new JButton("저장하기");
        completeButton = new JButton("✅완료 처리");
        completedPlansButton = new JButton("완료된 기록");

        addButton.setFont(buttonFont);//추가버튼 글씨 크기 조절
        deleteButton.setFont(buttonFont);//삭제버튼 글씨 크기 조절
        saveButton.setFont(buttonFont);//저장버튼 글씨 크기 조절
        completeButton.setFont(buttonFont);//완료버튼 글씨 크기 조절
        completedPlansButton.setFont(buttonFont);//기록버튼 글씨 크기 조절

        bottomPanel.add(addButton);//bottomPanel에 버튼들 추가
        bottomPanel.add(deleteButton);
        bottomPanel.add(saveButton);
        bottomPanel.add(completeButton);
        bottomPanel.add(completedPlansButton);

        add(bottomPanel, BorderLayout.SOUTH);

        planList.addMouseListener(new MouseAdapter() {//MouseListener 마우스 움직임
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 1) {//한번 클릭
                    int index = planList.locationToIndex(e.getPoint());
                    if (index != -1) {
                        String item = listModel.getElementAt(index);

                        if (item.startsWith("☐ ")) {
                            String newItem = "✅ " + item.substring(2);
                            listModel.setElementAt(newItem, index);
                        }
                        else if (item.startsWith("✅ ")) {
                            String newItem = "☐ " + item.substring(2);
                            listModel.setElementAt(newItem, index);
                        }
                    }
                }
            }
        });

        addButton.addActionListener(e -> {//클릭함
            String newPlan = JOptionPane.showInputDialog(null, "계획을 입력하세요(예: 자바 공부 | 기간:내일까지)");
            if (newPlan != null && !newPlan.trim().isEmpty()) {
                listModel.addElement("☐ " + newPlan);
            }
        });

        deleteButton.addActionListener(e -> {
            int selectedIndex = planList.getSelectedIndex();
            if (selectedIndex != -1) {
                listModel.remove(selectedIndex);
            } else {
                JOptionPane.showMessageDialog(null, "삭제할 계획을 선택해주세요!");
            }
        });

        saveButton.addActionListener(e -> {
            boolean hasCompleted = moveCompletedPlansToRecord();//완료된 항목을 먼저 정리해서 파일에 기록
            savePlansToFile();//정리 후 남은 항목들만 plans.txt에 저장

            if(hasCompleted) {
                JOptionPane.showMessageDialog(null, "✅완료된 항목은 기록에 남기고, 남은 계획만 plans.txt에 저장했어요.");
            } else {
                JOptionPane.showMessageDialog(null, "남은 계획을 plans.txt에 저장했어요.");
            }
        });

        completeButton.addActionListener(e -> {
            JOptionPane.showMessageDialog(null, "저장하기 버튼을 누르면 체크된 항목이 자동으로 기록되고 사라져요!🎉");
        });

        completedPlansButton.addActionListener(e -> showCompletedPlans());//기록 창 띄우기

        loadPlansFromFile();
        setVisible(true);//창 띄우기
    }

    private boolean moveCompletedPlansToRecord() {//체크된 계획들을 완료 처리하고 메인 목록에서 삭제
        ArrayList<String> completedList = new ArrayList<>();

        for (int i = listModel.getSize() - 1; i >= 0; i--) {//목록을 뒤에서부터 체크된 계획 확인 및 제거
            String item = listModel.getElementAt(i);

            if (item.startsWith("✅ ")) {//✅체크가 되어 있으면 기록에 추가, 메인 목록에서 삭제
                completedList.add(item);
                listModel.remove(i);
            }
        }

        if (completedList.isEmpty()) {
            return false;//완료된 계획이 없었음
        }

        for (String plan : completedList) {//파일 저장
            saveCompletedPlan(plan);//complete_plans.txt에 추가 저장
        }

        return true;//완료된 계획이 있었음
    }

    private void saveCompletedPlan(String completedPlan) {//완료된 계획을 'complete_plans.txt' 파일에 추가 저장
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("complete_plans.txt", true))) {
            writer.write(completedPlan);
            writer.newLine();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "ㅇㅁㅇ.. 완료된 계획 저장 중에 오류가 났어요ㅠㅅㅠ");
        }
    }

    private void showCompletedPlans() {//기록 창
        StringBuilder completedPlans = new StringBuilder("--- ✅ 완료된 계획 기록 목록 ✅ ---\n\n");

        try (BufferedReader reader = new BufferedReader(new FileReader("complete_plans.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                completedPlans.append(line).append("\n");
            }
        } catch (IOException e) {
            completedPlans.append("아직 완료된 계획이 없거나 파일을 찾을 수 없어요 ㅠㅅㅠ\n");
        }

        JTextArea textArea = new JTextArea(completedPlans.toString());
        textArea.setFont(new Font("Malgun Gothic", Font.PLAIN, 14));
        textArea.setEditable(false);

        JDialog dialog = new JDialog(this, "✅완료된 계획 기록", true);
        dialog.add(new JScrollPane(textArea));
        dialog.setSize(350, 400);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void savePlansToFile(){//파일 계획 저장 함수
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("plans.txt"))) {
            for (int i = 0; i < listModel.getSize(); i++){//목록에 있는 (남은) 모든 계획 하나씩 가져옴
                writer.write(listModel.getElementAt(i));//파일에 쓰기
                writer.newLine();
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "ㅇㅁㅇ..저장하는 중에 오류가 났어요ㅠㅅㅠ");
        }
    }

    private void loadPlansFromFile() {//파일 계획 저장 불러오기 함수
        File file = new File("plans.txt");
        if (!file.exists()) return;//plans.txt 파일이 없으면 그냥 아무것도 안 하고 끝내기

        try (BufferedReader reader = new BufferedReader(new FileReader("plans.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {//파일 내용 한줄씩
                listModel.addElement(line);//목록에 추가
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "ㅇㅁㅇ..계획을 불러오는 중에 오류가 났어요ㅠㅅㅠ");
        }
    }

    public static void main(String[] args) {
        new StudyManager1();//StudyManager 객체를 만들어 프로그램 시작
    }
}