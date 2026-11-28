import gui.*;
import model.*;
import filehandling.*;
import javax.swing.*;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.nio.file.attribute.PosixFilePermissions;
import java.lang.reflect.Field;
import java.util.*;
import javax.imageio.ImageIO;

/** Test-only Swing component driver. Never run against real project data. */
public class GuiAcceptanceTest {
    static MainFrame main;
    static LoginFrame login;
    static Object emp, dept;
    static final ArrayList<String> messages = new ArrayList<>();
    static final Set<Window> handled = new HashSet<>();
    static int answer = JOptionPane.YES_OPTION;
    static int passed, failed;
    static Path evidence;
    interface Check { void run() throws Exception; }
    static void test(String name, Check body) {
        messages.clear();
        try { body.run(); passed++; System.out.println("PASSED: " + name); }
        catch (Throwable e) { failed++; System.out.println("FAILED: " + name + " -- " + e); }
    }
    static void require(boolean value, String detail) {
        if (!value) throw new AssertionError(detail + "; dialogs=" + messages);
    }
    static Object field(Object owner, String name) throws Exception {
        Field f=owner.getClass().getDeclaredField(name); f.setAccessible(true); return f.get(owner);
    }
    static void text(Object owner, String name, String value) throws Exception {
        ((JTextComponent)field(owner,name)).setText(value);
    }
    static JComboBox<?> combo(Object owner, String name) throws Exception { return (JComboBox<?>)field(owner,name); }
    static JTable table(Object owner, String name) throws Exception { return (JTable)field(owner,name); }
    static java.util.List<Component> children(Component c) {
        ArrayList<Component> out=new ArrayList<>(); out.add(c);
        if(c instanceof Container) for(Component child:((Container)c).getComponents()) out.addAll(children(child));
        return out;
    }
    static AbstractButton button(Object root, String label) {
        for(Component c:children((Component)root))
            if(c instanceof AbstractButton && label.equals(((AbstractButton)c).getText())) return (AbstractButton)c;
        throw new AssertionError("Button missing: " + label);
    }
    static void click(Object root,String label) { button(root,label).doClick(0); }
    static void dialog(String fragment) { require(messages.toString().toLowerCase().contains(fragment.toLowerCase()),"Expected dialog " + fragment); }
    static void select(Object owner,String name,int id) throws Exception {
        JTable t=table(owner,name);
        for(int i=0;i<t.getRowCount();i++) if(((Number)t.getValueAt(i,0)).intValue()==id) {t.setRowSelectionInterval(i,i);return;}
        throw new AssertionError("Missing table ID " + id);
    }
    static void fill(int id,String type) throws Exception {
        click(emp,"Clear / New Form");
        text(emp,"idField",""+id); text(emp,"nameField", "أحمد, \"Ali\"");
        text(emp,"ageField","30"); text(emp,"positionField","Developer");
        combo(emp,"departmentCombo").setSelectedItem("IT"); combo(emp,"typeCombo").setSelectedItem(type);
        text(emp,"basicSalaryField","15000");text(emp,"bonusField","2000");
        text(emp,"hourlyRateField","100");text(emp,"hoursWorkedField","80");
    }
    static void departments(int id,String name) throws Exception {
        click(dept,"Clear / New Form"); text(dept,"deptIdField",""+id);text(dept,"deptNameField",name);
    }
    static void login() throws Exception {
        login=new LoginFrame(); login.setVisible(true);
        text(login,"usernameField","admin");text(login,"passwordField","123");click(login,"L O G I N");
        main=null;
        for(Window w:Window.getWindows()) if(w instanceof MainFrame && w.isShowing()) main=(MainFrame)w;
        require(main!=null,"Dashboard opened"); emp=field(main,"employeePanel");dept=field(main,"departmentPanel");
    }
    static void snapshot(String name) throws Exception {
        main.validate();
        BufferedImage image=new BufferedImage(main.getWidth(),main.getHeight(),BufferedImage.TYPE_INT_RGB);
        Graphics2D g=image.createGraphics();main.printAll(g);g.dispose();
        ImageIO.write(image,"png",evidence.resolve(name+".png").toFile());
    }
    static byte[] bytes(String file) throws Exception {return Files.readAllBytes(Path.of("data",file+".csv"));}
    static void same(byte[] before,String file) throws Exception {require(Arrays.equals(before,bytes(file)),file+" unchanged");}
    static void employeeView() {click(main,"Employees");click(emp,"Show All");}
    static void departmentView() {click(main,"Departments");}
    static void invalid(String field,String value,String type) throws Exception {
        fill(90,type);text(emp,field,value);byte[] before=bytes("employees");
        click(emp,"Add");dialog("Validation Error");same(before,"employees");
        require(main.getEmployeeManager().searchEmployeeByID(90)==null,"Invalid employee not added");
    }
    static void core() throws Exception {
        login=new LoginFrame();login.setVisible(true);
        test("5.1 blank login rejected",()->{click(login,"L O G I N");dialog("Missing Credentials");require(login.isShowing(),"Login remains");});
        test("5.1 incorrect login rejected",()->{text(login,"usernameField","admin");text(login,"passwordField","wrong");click(login,"L O G I N");dialog("Login Error");require(login.isShowing(),"Login remains");});
        login.dispose(); login();
        test("5.1 valid login and first launch",()->{require(!login.isDisplayable(),"Login disposed");require(main.getEmployeeManager().getEmployeeCount()==0,"Empty employees");require(main.getDepartmentManager().getDepartmentCount()==5,"Default departments");snapshot("dashboard-first-launch");});
        employeeView();
        test("5.2 dynamic full-time/part-time fields",()->{fill(101,"Full-Time");require(((Component)field(emp,"basicSalaryField")).isShowing(),"Basic visible");require(!((Component)field(emp,"hourlyRateField")).isShowing(),"Rate hidden");combo(emp,"typeCombo").setSelectedItem("Part-Time");require(((Component)field(emp,"hourlyRateField")).isShowing(),"Rate visible");require(!((Component)field(emp,"basicSalaryField")).isShowing(),"Basic hidden");});
        for(String f:new String[]{"idField","nameField","ageField","positionField","basicSalaryField","bonusField"}) test("8 required "+f,()->invalid(f,"","Full-Time"));
        for(String f:new String[]{"hourlyRateField","hoursWorkedField"}) test("8 required "+f,()->invalid(f,"","Part-Time"));
        for(String v:new String[]{"abc","1.5","2147483648","0","-1"}) {
            test("8 employee ID "+v,()->invalid("idField",v,"Full-Time"));
            test("8 employee age "+v,()->invalid("ageField",v,"Full-Time"));
        }
        for(String f:new String[]{"basicSalaryField","bonusField","hourlyRateField","hoursWorkedField"})
            for(String v:new String[]{"abc","-1","NaN","Infinity"}) test("8 numeric "+f+"="+v,()->invalid(f,v,f.startsWith("hour")?"Part-Time":"Full-Time"));
        test("8 department selection required",()->{fill(90,"Full-Time");combo(emp,"departmentCombo").setSelectedIndex(-1);click(emp,"Add");dialog("valid department");});
        test("8 unsupported type rejected",()->{fill(90,"Full-Time");combo(emp,"typeCombo").setSelectedIndex(-1);click(emp,"Add");dialog("Unsupported employee type");});
        test("5.2 add full-time and salary 17000",()->{fill(101,"Full-Time");click(emp,"Add");dialog("Employee added successfully");Employee e=EmployeeFileHandler.loadEmployees().get(0);require(e instanceof FullTimeEmployee && e.calculateSalary()==17000,"Stored full-time");require(table(emp,"employeeTable").getValueAt(0,7).equals("17,000.00"),"Displayed salary");});
        test("5.2 add part-time and salary 8000",()->{fill(102,"Part-Time");text(emp,"nameField","Mona");combo(emp,"departmentCombo").setSelectedItem("Finance");click(emp,"Add");dialog("success");Employee e=main.getEmployeeManager().searchEmployeeByID(102);require(e instanceof PartTimeEmployee && e.calculateSalary()==8000,"Part-time salary");require(table(emp,"employeeTable").getValueAt(1,7).equals("8,000.00"),"Displayed part-time salary");});
        test("8 zero salary accepted",()->{fill(103,"Full-Time");text(emp,"basicSalaryField","0");text(emp,"bonusField","0");click(emp,"Add");dialog("success");require(main.getEmployeeManager().searchEmployeeByID(103).calculateSalary()==0,"Zero");});
        test("8 duplicate employee ID rejected",()->{fill(101,"Full-Time");byte[] b=bytes("employees");click(emp,"Add");dialog("already exists");same(b,"employees");});
        test("5.3 table includes every information category",()->{require(table(emp,"employeeTable").getColumnCount()==8 && table(emp,"employeeTable").getRowCount()==3,"Table rows/columns");snapshot("employees-default");});
        test("5.4 no selection update",()->{click(emp,"Clear / New Form");click(emp,"Update");dialog("No Employee Selected");});
        test("5.5 no selection delete",()->{click(emp,"Delete Selected");dialog("No Employee Selected");});
        test("5.4 row selection fills all edit fields",()->{select(emp,"employeeTable",101);require(((JTextField)field(emp,"nameField")).getText().equals("أحمد, \"Ali\""),"Name preserved");require(((JTextField)field(emp,"bonusField")).getText().equals("2000.0"),"Bonus populated");});
        test("5.4 duplicate updated ID rejected",()->{text(emp,"idField","102");byte[] b=bytes("employees");click(emp,"Update");dialog("already assigned");same(b,"employees");});
        test("5.4 invalid update rejected",()->{text(emp,"idField","101");text(emp,"ageField","-1");byte[] b=bytes("employees");click(emp,"Update");dialog("positive integer");same(b,"employees");});
        test("5.4 update type and all salary fields",()->{select(emp,"employeeTable",102);text(emp,"idField","202");text(emp,"nameField","Updated Mona");text(emp,"ageField","31");text(emp,"positionField","Lead");combo(emp,"typeCombo").setSelectedItem("Full-Time");text(emp,"basicSalaryField","20000.25");text(emp,"bonusField","500.75");click(emp,"Update");dialog("Employee Updated");Employee e=main.getEmployeeManager().searchEmployeeByID(202);require(e instanceof FullTimeEmployee && e.calculateSalary()==20501 && e.getAge()==31,"Updated object");});
        test("5.6 search ID",()->{combo(emp,"searchCriteriaCombo").setSelectedItem("By ID");text(emp,"searchInputField","202");click(emp,"Search");require(table(emp,"employeeTable").getRowCount()==1,"One match");});
        test("3 search name ignores case",()->{click(emp,"Show All");combo(emp,"searchCriteriaCombo").setSelectedItem("By Name");text(emp,"searchInputField","uPdAtEd");click(emp,"Search");require(table(emp,"employeeTable").getRowCount()==1,"Name match");});
        test("5.6 missing search result",()->{text(emp,"searchInputField","zzzz");click(emp,"Search");dialog("Not Found");require(table(emp,"employeeTable").getRowCount()==0,"Empty result");});
        test("5.6 invalid search ID",()->{combo(emp,"searchCriteriaCombo").setSelectedItem("By ID");text(emp,"searchInputField","abc");click(emp,"Search");dialog("Invalid Search ID");});
        test("5.6 blank search",()->{text(emp,"searchInputField","");click(emp,"Search");dialog("Empty Search Query");});
        test("5.6 department filter and scoped search",()->{click(emp,"Show All");combo(emp,"departmentFilterCombo").setSelectedItem("IT");require(table(emp,"employeeTable").getRowCount()==2,"IT rows");text(emp,"searchInputField","202");click(emp,"Search");dialog("not found");});
        test("5.6 empty department message",()->{combo(emp,"departmentFilterCombo").setSelectedItem("Sales");dialog("No Matching Employees");});
        test("5.5 deletion cancel preserves disk",()->{click(emp,"Show All");select(emp,"employeeTable",103);byte[] b=bytes("employees");answer=JOptionPane.NO_OPTION;click(emp,"Delete Selected");answer=JOptionPane.YES_OPTION;dialog("Confirm Delete");same(b,"employees");});
        test("5.5 deletion confirmed saves",()->{click(emp,"Delete Selected");dialog("Deleted");require(main.getEmployeeManager().searchEmployeeByID(103)==null,"Deleted");require(EmployeeFileHandler.loadEmployees().size()==2,"Disk count");});
        departmentView();
        test("4.3 department add",()->{departments(9,"Research, \"بحث\"");click(dept,"Add");dialog("Department Added");require(DepartmentFileHandler.loadDepartments().size()==6,"Saved department");});
        test("4.3 duplicate department ID",()->{departments(9,"Other");click(dept,"Add");dialog("already exists");});
        test("4.3 case-insensitive duplicate name",()->{departments(10,"iT");click(dept,"Add");dialog("case-insensitive");});
        test("8 missing department name",()->{departments(10,"");click(dept,"Add");dialog("both Department");});
        test("8 invalid department ID",()->{departments(10,"Other");text(dept,"deptIdField","abc");click(dept,"Add");dialog("valid integer");});
        test("Department in-use deletion blocked",()->{select(dept,"departmentTable",1);click(dept,"Delete Selected");dialog("cannot");require(main.getDepartmentManager().searchDepartmentByID(1)!=null,"Department remains");});
        test("Department deletion cancel and confirm",()->{select(dept,"departmentTable",9);byte[] b=bytes("departments");answer=JOptionPane.NO_OPTION;click(dept,"Delete Selected");answer=JOptionPane.YES_OPTION;same(b,"departments");click(dept,"Delete Selected");dialog("Deleted");require(main.getDepartmentManager().searchDepartmentByID(9)==null,"Removed");});
        test("6 dashboard welcome and navigation",()->{
            click(main,"Dashboard"); Object dash=field(main,"dashboardPanel");
            boolean welcome=false;
            for(Component c:children((Component)dash))if(c instanceof JLabel && ((JLabel)c).getText().contains("Welcome"))welcome=true;
            require(welcome,"Welcome message"); snapshot("dashboard-populated");
            click(dash,"Open Employees");require(((Component)emp).isShowing(),"Employee navigation");
            click(main,"Dashboard");click(dash,"Open Departments");require(((Component)dept).isShowing(),"Department navigation");
        });
        test("Department delete requires selection",()->{departmentView();click(dept,"Clear / New Form");click(dept,"Delete Selected");dialog("No Department Selected");});
        test("6 logout cancel then confirm",()->{answer=JOptionPane.NO_OPTION;click(main,"L O G O U T");require(main.isShowing(),"Cancel remains");answer=JOptionPane.YES_OPTION;click(main,"L O G O U T");require(!main.isDisplayable(),"Dashboard disposed");boolean found=false;for(Window w:Window.getWindows())if(w instanceof LoginFrame && w.isShowing())found=true;require(found,"Login reappears");});
    }
    static void restart() throws Exception {
        login();employeeView();
        test("9 fresh JVM startup restores GUI rows, update and deletion",()->{require(table(emp,"employeeTable").getRowCount()==2,"Two saved rows");Employee e=main.getEmployeeManager().searchEmployeeByID(202);require(e.getFullName().equals("Updated Mona")&&e.getAge()==31&&e.getPosition().equals("Lead")&&e.calculateSalary()==20501,"Updated fields persisted");require(main.getEmployeeManager().searchEmployeeByID(103)==null,"Deleted stays absent");require(main.getEmployeeManager().searchEmployeeByID(101).getDepartment().equals("IT"),"Department preserved");});
        test("Delete all through GUI",()->{while(table(emp,"employeeTable").getRowCount()>0){table(emp,"employeeTable").setRowSelectionInterval(0,0);click(emp,"Delete Selected");}departmentView();while(table(dept,"departmentTable").getRowCount()>0){table(dept,"departmentTable").setRowSelectionInterval(0,0);click(dept,"Delete Selected");}require(EmployeeFileHandler.loadEmployees().isEmpty()&&DepartmentFileHandler.loadDepartments().isEmpty(),"Both empty");});
    }
    static void empty() throws Exception {login();test("Saved empty collections survive GUI restart",()->{require(main.getEmployeeManager().getEmployeeCount()==0&&main.getDepartmentManager().getDepartmentCount()==0,"No restored defaults");employeeView();fill(1,"Full-Time");click(emp,"Add");dialog("valid department");});}
    static void readOnlyData(Check operation) throws Exception {
        Files.setPosixFilePermissions(Path.of("data"),PosixFilePermissions.fromString("r-x------"));
        try {operation.run();}
        finally {Files.setPosixFilePermissions(Path.of("data"),PosixFilePermissions.fromString("rwx------"));}
    }
    static void errors(String mode) throws Exception {
        if(mode.equals("startup-error")) {
            login=new LoginFrame();login.setVisible(true);
            test("5.7 GUI startup reports corrupt/unreadable CSV",()->{text(login,"usernameField","admin");text(login,"passwordField","123");click(login,"L O G I N");dialog("CSV File Error");require(login.isShowing(),"Login stays available");});return;
        }
        login();employeeView();fill(101,"Full-Time");click(emp,"Add");
        if(mode.equals("write-error")) {
            test("8 GUI save permission error and memory recovery",()->{byte[] b=bytes("employees");Files.setPosixFilePermissions(Path.of("data"),PosixFilePermissions.fromString("r-x------"));try{fill(102,"Full-Time");click(emp,"Add");dialog("CSV File Save Error");same(b,"employees");require(main.getEmployeeManager().searchEmployeeByID(102)==null,"Failed add removed from memory");}finally{Files.setPosixFilePermissions(Path.of("data"),PosixFilePermissions.fromString("rwx------"));}});
            test("8 failed employee update reloads original record",()->{
                select(emp,"employeeTable",101); text(emp,"nameField","Unsaved change");byte[] b=bytes("employees");
                readOnlyData(()->{click(emp,"Update");dialog("CSV File Save Error");same(b,"employees");
                    require(main.getEmployeeManager().searchEmployeeByID(101).getFullName().equals("أحمد, \"Ali\""),"Original employee reloaded");
                    require(table(emp,"employeeTable").getSelectedRow()==-1,"Stale selection cleared");});
            });
            test("8 failed employee delete reloads original record",()->{
                select(emp,"employeeTable",101);byte[] b=bytes("employees");
                readOnlyData(()->{click(emp,"Delete Selected");dialog("CSV File Save Error");same(b,"employees");
                    require(main.getEmployeeManager().searchEmployeeByID(101)!=null,"Employee restored");});
            });
            test("8 failed department delete reloads original record",()->{
                departmentView();select(dept,"departmentTable",2);byte[] b=bytes("departments");
                readOnlyData(()->{click(dept,"Delete Selected");dialog("CSV File Save Error");same(b,"departments");
                    require(main.getDepartmentManager().searchDepartmentByID(2)!=null,"Department restored");});
            });
        } else if(mode.equals("rename-error")) {
            test("Unsafe optional department rename removed",()->{
                departmentView(); byte[] before=bytes("departments");
                for(Component c:children((Component)dept)) if(c instanceof AbstractButton)
                    require(!"Update".equals(((AbstractButton)c).getText()),"No rename action");
                same(before,"departments");
                require(main.getEmployeeManager().searchEmployeeByID(101).getDepartment().equals("IT"),"Employee department preserved");
            });
        } else if(mode.equals("corrupt-during-save")) {
            test("8 failed reload after save blocks stale editing",()->{
                Files.writeString(Path.of("data/employees.csv"),"corrupt\n");
                fill(102,"Full-Time");click(emp,"Add");dialog("CSV File Save Error");dialog("Recovery Failed");
                require(!main.isDisplayable(),"Stale dashboard disposed");
                LoginFrame recoveryLogin=null;
                for(Window w:Window.getWindows()) if(w instanceof LoginFrame && w.isShowing()) recoveryLogin=(LoginFrame)w;
                require(recoveryLogin!=null,"Returned to login");
                text(recoveryLogin,"usernameField","admin");text(recoveryLogin,"passwordField","123");
                click(recoveryLogin,"L O G I N");dialog("CSV File Error");
                require(recoveryLogin.isShowing(),"Corrupt data cannot reopen dashboard");
                require(Files.readString(Path.of("data/employees.csv")).equals("corrupt\n"),"Corrupt file unchanged");
            });
        }
    }

    // Check visible bounds: doClick alone can activate a button even when clipped.
    static void fullyVisible(Component component) {
        require(component.isShowing(), "Component showing");
        Rectangle visible = new Rectangle(0, 0, component.getWidth(), component.getHeight());
        Component current = component;
        while (current.getParent() != null) {
            visible.translate(current.getX(), current.getY());
            current = current.getParent();
            require(new Rectangle(0,0,current.getWidth(),current.getHeight()).contains(visible),
                    "Control clipped by " + current.getClass().getSimpleName() + ": " + visible);
        }
    }
    static void reachable(JComponent component) {
        // Drive the form scrollbar, as a user would, rather than the text field's
        // own horizontal text-scrolling method.
        Container parent = component.getParent();
        while (parent != null && !(parent instanceof JScrollPane)) parent = parent.getParent();
        if (parent instanceof JScrollPane) {
            JScrollPane scroll = (JScrollPane) parent;
            Rectangle bounds = SwingUtilities.convertRectangle(component.getParent(), component.getBounds(),
                    scroll.getViewport().getView());
            scroll.getVerticalScrollBar().setValue(bounds.y);
        }
        fullyVisible(component);
    }
    static void layout() throws Exception {
        login();
        for (int[] size : new int[][]{{1160,720},{1020,640},{1440,900}}) {
            main.setSize(size[0],size[1]); main.validate();
            employeeView(); main.validate();
            snapshot("employees-"+size[0]+"x"+size[1]);
            test("6 employee toolbar controls visible at "+size[0]+"x"+size[1],()->{
                for(String label:new String[]{"Search","Show All"})fullyVisible(button(emp,label));
                fullyVisible((Component)field(emp,"departmentFilterCombo"));
            });
            test("6 required employee form fields visible at "+size[0]+"x"+size[1],()->{
                for(String type:new String[]{"Full-Time","Part-Time"}) {
                    combo(emp,"typeCombo").setSelectedItem(type); main.validate();
                    for(String fieldName:new String[]{"idField","nameField","ageField","departmentCombo","positionField","typeCombo"})reachable((JComponent)field(emp,fieldName));
                    for(String fieldName:type.equals("Full-Time")?new String[]{"basicSalaryField","bonusField"}:new String[]{"hourlyRateField","hoursWorkedField"})reachable((JComponent)field(emp,fieldName));
                    snapshot("employee-form-"+type+"-"+size[0]+"x"+size[1]);
                }
            });
            departmentView(); main.validate();
            snapshot("departments-"+size[0]+"x"+size[1]);
            test("6 department actions visible at "+size[0]+"x"+size[1],()->{
                for(String label:new String[]{"Add","Clear / New Form","Delete Selected"})fullyVisible(button(dept,label));
                fullyVisible((Component)field(dept,"deptNameField"));
            });
        }
    }
    static void extra() throws Exception {
        login(); employeeView();
        test("4.3 department dropdown is not editable",()->require(!combo(emp,"departmentCombo").isEditable(),"No arbitrary typed department"));
        test("5.2 fractional part-time salary and edit fields",()->{fill(101,"Part-Time");text(emp,"hourlyRateField","100.25");text(emp,"hoursWorkedField","80.5");click(emp,"Add");select(emp,"employeeTable",101);require(((JTextField)field(emp,"hourlyRateField")).getText().equals("100.25"),"Rate preserved in form");require(((JTextField)field(emp,"hoursWorkedField")).getText().equals("80.5"),"Hours preserved in form");require(table(emp,"employeeTable").getValueAt(0,7).equals("8,070.13"),"Rounded total salary");});
        test("5.3 table preserves fractional pay breakdown",()->require(table(emp,"employeeTable").getValueAt(0,6).toString().contains("100.25"),"Rate displayed without losing cents"));
        test("5.4 invalid numeric update leaves stored record unchanged",()->{select(emp,"employeeTable",101);text(emp,"hourlyRateField","NaN");byte[] b=bytes("employees");click(emp,"Update");dialog("Validation Error");same(b,"employees");});
        departmentView();
        test("Department failed add recovers memory",()->{byte[] b=bytes("departments");Files.setPosixFilePermissions(Path.of("data"),PosixFilePermissions.fromString("r-x------"));try{departments(9,"Blocked");click(dept,"Add");dialog("CSV File Save Error");same(b,"departments");require(main.getDepartmentManager().searchDepartmentByID(9)==null,"No phantom department");}finally{Files.setPosixFilePermissions(Path.of("data"),PosixFilePermissions.fromString("rwx------"));}});
        test("5.6 department filtering matches differently cased saved value",()->{Employee e=main.getEmployeeManager().searchEmployeeByID(101);e.setDepartment("it");main.getEmployeeManager().updateEmployee(101,e);main.dispose();login();employeeView();combo(emp,"departmentFilterCombo").setSelectedItem("IT");require(table(emp,"employeeTable").getRowCount()==1,"Case-insensitive department matching");});
        test("5.7 part-time survives second login",()->{main.dispose();login();Employee e=main.getEmployeeManager().searchEmployeeByID(101);require(e instanceof PartTimeEmployee && ((PartTimeEmployee)e).getHourlyRate()==100.25 && ((PartTimeEmployee)e).getHoursWorked()==80.5,"Persisted part-time fields");});
    }
    public static void main(String[] args) throws Exception {
        if(!Files.exists(Path.of(".gui-test-sandbox")))throw new IllegalStateException("Use isolated runner");
        evidence=Path.of(args[1]);Files.createDirectories(evidence);
        if(args[0].equals("main-entry")) gui.Main.main(new String[0]);
        SwingUtilities.invokeAndWait(()->{
            javax.swing.Timer dialogs=new javax.swing.Timer(30,event->{for(Window w:Window.getWindows())if(w instanceof JDialog&&w.isShowing()&&!handled.contains(w))for(Component c:children(w))if(c instanceof JOptionPane){handled.add(w);JOptionPane p=(JOptionPane)c;messages.add(((JDialog)w).getTitle()+": "+p.getMessage());p.setValue(p.getOptionType()==JOptionPane.YES_NO_OPTION?answer:JOptionPane.OK_OPTION);}});
            dialogs.start();
            try {switch(args[0]){case "main-entry":
                    test("5.1 real gui.Main opens login first",()->{boolean found=false;for(Window w:Window.getWindows()){if(w instanceof LoginFrame && w.isShowing()){login=(LoginFrame)w;found=true;}require(!(w instanceof MainFrame && w.isShowing()),"No dashboard before login");}require(found,"Main login visible");});
                    test("5.1 login from real Main opens dashboard",()->{text(login,"usernameField","admin");text(login,"passwordField","123");click(login,"L O G I N");boolean found=false;for(Window w:Window.getWindows())if(w instanceof MainFrame && w.isShowing())found=true;require(found,"Dashboard after authentication");});break;
                    case "part-restart":login();test("5.7 fresh JVM restores fractional part-time employee",()->{Employee e=main.getEmployeeManager().searchEmployeeByID(101);require(e instanceof PartTimeEmployee && ((PartTimeEmployee)e).getHourlyRate()==100.25 && ((PartTimeEmployee)e).getHoursWorked()==80.5,"Part-time fields restored");});break;
                    case "layout":layout();break;case "extra":extra();break;case "core":core();break;case "restart":restart();break;case "empty":empty();break;case "exit":login=new LoginFrame();login.setVisible(true);System.out.println("EXIT_BUTTON_INVOKED");click(login,"E X I T");break;default:errors(args[0]);}}
            catch(Throwable ex){failed++;ex.printStackTrace();}
            finally {dialogs.stop();for(Window w:Window.getWindows())w.dispose();}
        });
        System.out.println("TOTAL: "+passed+" passed, "+failed+" failed");System.exit(failed==0?0:1);
    }
}
