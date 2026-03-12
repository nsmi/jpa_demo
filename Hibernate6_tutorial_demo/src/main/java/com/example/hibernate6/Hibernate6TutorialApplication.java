package com.example.hibernate6;

import com.example.hibernate6.dto.UserDto;
import com.example.hibernate6.entity.User;
import com.example.hibernate6.service.UserService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.List;

/**
 * ============================================================
 * Hibernate6TutorialApplication - Spring Boot エントリーポイント
 * ============================================================
 * Hibernate 4 版との起動方法の違い:
 *   Hibernate 4:
 *     new ClassPathXmlApplicationContext("applicationContext.xml") で
 *     手動でコンテナを起動し、getBean() でサービスを取得した。
 *
 *   Hibernate 6 (Spring Boot):
 *     @SpringBootApplication を付けたクラスで SpringApplication.run() を呼ぶだけ。
 *     Auto-configuration が DataSource / EntityManagerFactory /
 *     TransactionManager をすべて自動で生成・登録する。
 *
 * @SpringBootApplication の役割:
 *   以下の3つのアノテーションを合成したもの:
 *     @SpringBootConfiguration  → @Configuration と同等（Bean定義クラス）
 *     @EnableAutoConfiguration  → application.properties を読み Auto-configuration 適用
 *     @ComponentScan            → 同パッケージ以下の @Service/@Repository を自動検出
 *
 * CommandLineRunner:
 *   Spring Boot アプリ起動後に自動実行されるインターフェース。
 *   @Bean で登録すると、コンテナ起動完了後に run() メソッドが呼ばれる。
 *   Hibernate 4 の main() メソッドに相当する処理をここに書く。
 * ============================================================
 */
@SpringBootApplication
public class Hibernate6TutorialApplication {

    public static void main(String[] args) {
        SpringApplication.run(Hibernate6TutorialApplication.class, args);
    }

    /**
     * CommandLineRunner Bean
     * UserService を DI で受け取り、起動後に各メソッドを実行する。
     */
    @Bean
    public CommandLineRunner demo(UserService userService) {
        return args -> {

            System.out.println("============================================================");
            System.out.println(" Hibernate6 + SpringBoot3 setTupleTransformer チュートリアル");
            System.out.println("============================================================");

            // ─── テストデータ投入 ─────────────────────────────────────────────
            System.out.println("\n[1] テストデータを投入します...");
            userService.initTestData();
            System.out.println("    → 6件のユーザーを INSERT しました。");

            // ─── 通常の JPQL（Entity として取得）────────────────────────────────
            System.out.println("\n[2] 通常の JPQL（Entity として全件取得）");
            System.out.println("    使用: entityManager.createQuery(\"FROM User\", User.class)");
            System.out.println("─────────────────────────────────────────");
            List<User> users = userService.findAll();
            users.forEach(u -> System.out.println("    " + u));

            // ─── JPQL + setTupleTransformer ──────────────────────────────────────
            System.out.println("\n[3] JPQL + setTupleTransformer（AliasToBeanResultTransformer の代替）");
            System.out.println("    使用: query.unwrap(Query.class).setTupleTransformer(...)");
            System.out.println("─────────────────────────────────────────");
            List<UserDto> dtos = userService.findAllAsDto();
            dtos.forEach(d -> System.out.println("    " + d));

            // ─── JPQL + setParameter + setTupleTransformer ───────────────────────
            System.out.println("\n[4] JPQL + setParameter + setTupleTransformer（部署フィルタ）");
            System.out.println("    使用: query.setParameter(\"department\", \"開発部\")");
            System.out.println("─────────────────────────────────────────");
            List<UserDto> devDtos = userService.findByDepartmentAsDto("開発部");
            System.out.println("    「開発部」のユーザー (" + devDtos.size() + "件):");
            devDtos.forEach(d -> System.out.println("    " + d));

            // ─── Native SQL + addScalar + setTupleTransformer ───────────────────
            System.out.println("\n[5] Native SQL + addScalar + setTupleTransformer");
            System.out.println("    使用: createNativeQuery().unwrap(NativeQuery.class).addScalar(...)");
            System.out.println("─────────────────────────────────────────");
            List<UserDto> nativeDtos = userService.findAllAsDtoByNativeSql();
            nativeDtos.forEach(d -> System.out.println("    " + d));

            // ─── createNamedQuery() + setTupleTransformer ───────────────────────
            System.out.println("\n[6] createNamedQuery()（全件）+ setTupleTransformer");
            System.out.println("    使用: entityManager.createNamedQuery(\"User.findAllAsDto\")");
            System.out.println("    定義: META-INF/orm.xml の <named-query name=\"User.findAllAsDto\">");
            System.out.println("─────────────────────────────────────────");
            List<UserDto> namedDtos = userService.findAllAsDtoByNamedQuery();
            namedDtos.forEach(d -> System.out.println("    " + d));

            // ─── createNamedQuery() + setParameter + setTupleTransformer ────────
            System.out.println("\n[7] createNamedQuery()（部署フィルタ）+ setParameter");
            System.out.println("    使用: entityManager.createNamedQuery(\"User.findByDepartmentAsDto\")");
            System.out.println("─────────────────────────────────────────");
            List<UserDto> namedDevDtos = userService.findByDepartmentAsDtoByNamedQuery("営業部");
            System.out.println("    「営業部」のユーザー (" + namedDevDtos.size() + "件):");
            namedDevDtos.forEach(d -> System.out.println("    " + d));

            System.out.println("\n============================================================");
            System.out.println(" チュートリアル終了");
            System.out.println("============================================================");
        };
    }
}
