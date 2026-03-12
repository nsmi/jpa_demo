package com.example.jpademo.dto;

/**
 * ============================================================
 * UserDto - JPA 標準 API でのマッピング先 DTO
 * ============================================================
 * コンストラクタの役割:
 *
 *   ① 5引数コンストラクタ
 *      ・orm.xml の <constructor-result>（UserDtoMapping）で使用
 *      ・JPQL の SELECT NEW 構文で使用
 *
 *   ② 3引数コンストラクタ
 *      ・orm.xml の <constructor-result>（UserSummaryDtoMapping）で使用
 *
 * 前プロジェクト（ResultMapping_demo）との違い:
 *   セッター呼び出し（setTupleTransformer）を使わないため
 *   セッターはあってもなくても動作に影響しない。
 *   <constructor-result> はコンストラクタのみで値をセットする。
 * ============================================================
 */
public class UserDto {

    private Long    id;
    private String  name;
    private String  email;
    private Integer age;
    private String  department;

    /** ① 全カラムコンストラクタ（UserDtoMapping / SELECT NEW で使用） */
    public UserDto(Long id, String name, String email, Integer age, String department) {
        this.id = id; this.name = name; this.email = email;
        this.age = age; this.department = department;
    }

    /** ② 部分カラムコンストラクタ（UserSummaryDtoMapping で使用） */
    public UserDto(Long id, String name, String department) {
        this.id = id; this.name = name; this.department = department;
    }

    /** ③ デフォルトコンストラクタ */
    public UserDto() {}

    public Long    getId()                          { return id; }
    public void    setId(Long id)                   { this.id = id; }
    public String  getName()                        { return name; }
    public void    setName(String name)             { this.name = name; }
    public String  getEmail()                       { return email; }
    public void    setEmail(String email)           { this.email = email; }
    public Integer getAge()                         { return age; }
    public void    setAge(Integer age)              { this.age = age; }
    public String  getDepartment()                  { return department; }
    public void    setDepartment(String department) { this.department = department; }

    @Override
    public String toString() {
        return "UserDto{id=" + id + ", name='" + name + "', email='" + email
                + "', age=" + age + ", department='" + department + "'}";
    }
}
