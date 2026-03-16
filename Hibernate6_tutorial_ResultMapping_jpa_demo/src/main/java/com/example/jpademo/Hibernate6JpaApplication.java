package com.example.jpademo;

import com.example.jpademo.dto.UserDto;
import com.example.jpademo.entity.User;
import com.example.jpademo.service.UserService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.List;

/**
 * ============================================================
 * Hibernate6JpaApplication - JPA 標準 API チュートリアル
 * ============================================================
 */
@SpringBootApplication
public class Hibernate6JpaApplication {

    public static void main(String[] args) {
        SpringApplication.run(Hibernate6JpaApplication.class, args);
    }

    @Bean
    public CommandLineRunner demo(UserService svc) {
        return args -> {

            System.out.println("============================================================");
            System.out.println(" Hibernate6 + SpringBoot3 JPA 標準 API チュートリアル");
            System.out.println("============================================================");

            System.out.println("\n[1] テストデータを投入します...");
            svc.initTestData();
            System.out.println("    → 6件の User を INSERT しました。");

            // ── em.createQuery(jpql, Class) ────────────────────────────────────
            System.out.println("\n[2] em.createQuery(jpql, User.class)  ← TypedQuery<User>");
            System.out.println("─────────────────────────────────────────");
            svc.findAllEntity().forEach(u -> System.out.println("    " + u));

            System.out.println("\n[3] em.createQuery(\"SELECT NEW UserDto(...)\", UserDto.class)  ← TypedQuery<UserDto>");
            System.out.println("─────────────────────────────────────────");
            svc.findAllAsDtoByConstructorExpr().forEach(d -> System.out.println("    " + d));

            System.out.println("\n[4] em.createQuery(SELECT NEW + WHERE :dept, UserDto.class).setParameter(...)");
            System.out.println("─────────────────────────────────────────");
            svc.findByDepartmentAsDtoByConstructorExpr("開発部")
               .forEach(d -> System.out.println("    " + d));

            // ── em.createNativeQuery(sql, mappingName) ─────────────────────────
            System.out.println("\n[5] em.createNativeQuery(sql, \"UserDtoMapping\")  ← orm.xml の <sql-result-set-mapping>");
            System.out.println("─────────────────────────────────────────");
            svc.findAllAsDtoByNativeSql().forEach(d -> System.out.println("    " + d));

            System.out.println("\n[6] em.createNativeQuery(sql, \"UserDtoMapping\").setParameter(\"department\", ...)");
            System.out.println("─────────────────────────────────────────");
            svc.findByDepartmentAsDtoByNativeSql("営業部")
               .forEach(d -> System.out.println("    " + d));

            System.out.println("\n[7] em.createNativeQuery(sql, \"UserSummaryDtoMapping\")  ← 部分カラム（3引数コンストラクタ）");
            System.out.println("─────────────────────────────────────────");
            svc.findSummaryAsDtoByNativeSql().forEach(d ->
                System.out.println("    id=" + d.getId() + ", name=" + d.getName() + ", dept=" + d.getDepartment())
            );

            System.out.println("\n[8] em.createNativeQuery(sql, User.class)  ← エンティティクラスを直接指定");
            System.out.println("─────────────────────────────────────────");
            svc.findAllEntityByNativeSql().forEach(u -> System.out.println("    " + u));

            // ── em.createNamedQuery(name, Class) ───────────────────────────────
            System.out.println("\n[9] em.createNamedQuery(\"UserDao.findAll\", UserDto.class)  ← Named JPQL Query / TypedQuery<UserDto>");
            System.out.println("    定義: orm.xml の <named-query name=\"UserDao.findAll\">（SELECT NEW）");
            System.out.println("─────────────────────────────────────────");
            svc.findAllAsDtoByNamedQuery().forEach(d -> System.out.println("    " + d));

            System.out.println("\n[10] em.createNamedQuery(\"UserDao.findByDepartment\", UserDto.class).setParameter(...)");
            System.out.println("─────────────────────────────────────────");
            svc.findByDepartmentAsDtoByNamedQuery("人事部")
               .forEach(d -> System.out.println("    " + d));

            // ── em.createNamedQuery(name)（Named Native Query）─────────────────
            System.out.println("\n[11] em.createNamedQuery(\"UserDao.findAllNative\")  ← Named Native Query（result-set-mapping 紐付き）");
            System.out.println("     定義: orm.xml の <named-native-query result-set-mapping=\"UserDtoMapping\">");
            System.out.println("─────────────────────────────────────────");
            svc.findAllAsDtoByNamedNativeQuery().forEach(d -> System.out.println("    " + d));

            System.out.println("\n[12] em.createNamedQuery(\"UserDao.findByDepartmentNative\").setParameter(...)");
            System.out.println("─────────────────────────────────────────");
            svc.findByDepartmentAsDtoByNamedNativeQuery("開発部")
               .forEach(d -> System.out.println("    " + d));

            System.out.println("\n[13] em.createNamedQuery(\"UserDao.findSummaryNative\")  ← UserSummaryDtoMapping");
            System.out.println("─────────────────────────────────────────");
            svc.findSummaryAsDtoByNamedNativeQuery().forEach(d ->
                System.out.println("    id=" + d.getId() + ", name=" + d.getName() + ", dept=" + d.getDepartment())
            );

            System.out.println("\n[14] em.createNamedQuery(\"UserDao.findAllEntityNative\")  ← UserEntityMapping");
            System.out.println("─────────────────────────────────────────");
            svc.findAllEntityByNamedNativeQuery().forEach(u -> System.out.println("    " + u));

            // =========================================================
            // ★★★ SQLカラム数 ＞ DTOフィールド数 の検証 ★★★
            // =========================================================

            // ── 検証① createNativeQuery(sql, "UserDtoMapping") ──────────────────
            System.out.println("\n[15] 【検証①】余分カラムあり + createNativeQuery(sql, \"UserDtoMapping\")");
            System.out.println("     SQL: id, name, email, age, department, salary, created_at（7カラム）");
            System.out.println("     <constructor-result>: id, name, email, age, department（5カラムのみ定義）");
            System.out.println("     期待: salary / created_at は JPA が自動的に無視 → 例外なし");
            System.out.println("─────────────────────────────────────────");
            List<UserDto> extraMappingDtos = svc.findAllWithExtraColumns_NativeSqlMapping();
            System.out.println("     取得件数: " + extraMappingDtos.size() + "件（正常）");
            extraMappingDtos.forEach(d -> System.out.println("     " + d));

            // ── 検証②-A createNativeQuery(sql, User.class) + 余分カラム ──────────
            System.out.println("\n[16] 【検証②-A】余分カラムあり + createNativeQuery(sql, User.class)");
            System.out.println("     SQL: id, name, email, age, department, salary（6カラム）");
            System.out.println("     期待: salary は無視される → 例外なし（余分カラムはエラーにならない）");
            System.out.println("─────────────────────────────────────────");
            List<User> extraEntityUsers = svc.findAllWithExtraColumns_EntityClass();
            System.out.println("     取得件数: " + extraEntityUsers.size() + "件（正常）");
            extraEntityUsers.forEach(u -> System.out.println("     " + u));

            // ── 検証②-B createNativeQuery(sql, User.class) + 主キー欠落 ──────────
            System.out.println("\n[17] 【検証②-B】主キー欠落 + createNativeQuery(sql, User.class)");
            System.out.println("     SQL: name, email, age, department（id なし）");
            System.out.println("     期待: 主キーが取得できないためエラー発生（こちらが本当のエラーケース）");
            System.out.println("─────────────────────────────────────────");
            try {
                svc.findAllWithMissingPrimaryKey();
                System.out.println("     ※ 例外が発生しませんでした（予期外）");
            } catch (Exception e) {
                Throwable cause = e;
                while (cause.getCause() != null) cause = cause.getCause();
                System.out.println("     [例外発生] " + cause.getClass().getSimpleName()
                        + ": " + cause.getMessage());
            }

            // ── 検証③ Named Native Query（余分カラムあり）────────────────────────
            System.out.println("\n[17] 【検証③】余分カラムあり + Named Native Query");
            System.out.println("     定義: orm.xml の <named-native-query name=\"UserDao.findAllWithExtraColumns\">");
            System.out.println("           result-set-mapping=\"UserDtoMapping\" が自動フィルタとして機能");
            System.out.println("     期待: 例外なし、5カラムのみ UserDto にマッピング");
            System.out.println("─────────────────────────────────────────");
            List<UserDto> extraNamedDtos = svc.findAllWithExtraColumns_NamedNativeQuery();
            System.out.println("     取得件数: " + extraNamedDtos.size() + "件（正常）");
            extraNamedDtos.forEach(d -> System.out.println("     " + d));

            // ── 検証④ Named Native Query（email カラム欠落）────────────────────────────
            System.out.println("\n[18] 【検証④】AS で全カラム明示 + email を意図的に欠落 + Named Native Query");
            System.out.println("     定義: orm.xml の <named-native-query name=\"UserDao.findAllWithMissingEmailColumn\">");
            System.out.println("     SQL: id AS id, name AS name, age AS age, department AS department（email なし）");
            System.out.println("     <constructor-result>: email も定義済みだが ResultSet に存在しない");
            System.out.println("     期待: 欠落カラムは無視されず例外発生（余分カラムは無視されるが欠落カラムはエラー）");
            System.out.println("─────────────────────────────────────────");
            try {
                svc.findAllWithMissingEmailColumn_NamedNativeQuery();
                System.out.println("     ※ 例外が発生しませんでした（予期外）");
            } catch (Exception e) {
                Throwable cause = e;
                while (cause.getCause() != null) cause = cause.getCause();
                System.out.println("     [例外発生] " + cause.getClass().getSimpleName()
                        + ": " + cause.getMessage());
            }

            System.out.println("\n============================================================");
            System.out.println(" チュートリアル終了");
            System.out.println("============================================================");
        };
    }
}
