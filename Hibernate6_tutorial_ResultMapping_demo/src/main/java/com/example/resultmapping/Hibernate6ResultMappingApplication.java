package com.example.resultmapping;

import com.example.resultmapping.dto.UserDto;
import com.example.resultmapping.entity.User;
import com.example.resultmapping.service.UserService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.List;

/**
 * ============================================================
 * Hibernate6ResultMappingApplication
 * ============================================================
 * orm.xml の <sql-result-set-mapping> を使った
 * ResultMapping パターンのデモ。
 * ============================================================
 */
@SpringBootApplication
public class Hibernate6ResultMappingApplication {

    public static void main(String[] args) {
        SpringApplication.run(Hibernate6ResultMappingApplication.class, args);
    }

    @Bean
    public CommandLineRunner demo(UserService svc) {
        return args -> {

            System.out.println("============================================================");
            System.out.println(" Hibernate6 + SpringBoot3 orm.xml ResultMapping チュートリアル");
            System.out.println("============================================================");

            // テストデータ投入
            System.out.println("\n[1] テストデータを投入します...");
            svc.initTestData();
            System.out.println("    → 6件のユーザーを INSERT しました。");

            // 通常クエリ（Entity）
            System.out.println("\n[2] 通常の JPQL（Entity 取得）");
            System.out.println("─────────────────────────────────────────");
            svc.findAll().forEach(u -> System.out.println("    " + u));

            // ── アプローチ① Native SQL + SqlResultSetMapping ──────────────────
            System.out.println("\n[3] Native SQL + SqlResultSetMapping（createNativeQuery の第2引数にマッピング名）");
            System.out.println("    使用: entityManager.createNativeQuery(sql, \"UserDtoMapping\")");
            System.out.println("    定義: orm.xml の <sql-result-set-mapping name=\"UserDtoMapping\">");
            System.out.println("─────────────────────────────────────────");
            svc.findAllAsDtoByNativeSql().forEach(d -> System.out.println("    " + d));

            System.out.println("\n[4] Native SQL + SqlResultSetMapping + setParameter（部署フィルタ）");
            System.out.println("─────────────────────────────────────────");
            svc.findByDepartmentAsDtoByNativeSql("開発部")
               .forEach(d -> System.out.println("    " + d));

            // ── アプローチ② Named Native Query ──────────────────────────────────
            System.out.println("\n[5] Named Native Query（マッピング紐付き）全件");
            System.out.println("    使用: entityManager.createNamedQuery(\"User.findAllNative\")");
            System.out.println("    定義: orm.xml の <named-native-query result-set-mapping=\"UserDtoMapping\">");
            System.out.println("─────────────────────────────────────────");
            svc.findAllAsDtoByNamedNativeQuery().forEach(d -> System.out.println("    " + d));

            System.out.println("\n[6] Named Native Query + setParameter（部署フィルタ）");
            System.out.println("─────────────────────────────────────────");
            List<UserDto> namedFiltered = svc.findByDepartmentAsDtoByNamedNativeQuery("営業部");
            System.out.println("    「営業部」(" + namedFiltered.size() + "件):");
            namedFiltered.forEach(d -> System.out.println("    " + d));

            System.out.println("\n[7] Named Native Query - 部分カラム（UserSummaryDtoMapping: id, name, department のみ）");
            System.out.println("    定義: orm.xml の <sql-result-set-mapping name=\"UserSummaryDtoMapping\">");
            System.out.println("─────────────────────────────────────────");
            svc.findSummaryByNamedNativeQuery().forEach(d ->
                System.out.println("    id=" + d.getId() + ", name=" + d.getName() + ", dept=" + d.getDepartment())
            );

            System.out.println("\n[8] Named Native Query - エンティティマッピング（UserEntityMapping）");
            System.out.println("    定義: orm.xml の <entity-result entity-class=\"User\">");
            System.out.println("─────────────────────────────────────────");
            svc.findAllEntityByNamedNativeQuery().forEach(u -> System.out.println("    " + u));

            // ── アプローチ③ JPQL コンストラクタ式（SELECT NEW）──────────────────
            System.out.println("\n[9] JPQL コンストラクタ式（SELECT NEW）全件");
            System.out.println("    使用: createQuery(\"SELECT NEW UserDto(u.id,...) FROM User u\", UserDto.class)");
            System.out.println("─────────────────────────────────────────");
            svc.findAllAsDtoByConstructorExpression().forEach(d -> System.out.println("    " + d));

            System.out.println("\n[10] JPQL コンストラクタ式 + setParameter（部署フィルタ）");
            System.out.println("─────────────────────────────────────────");
            svc.findByDepartmentAsDtoByConstructorExpression("人事部")
               .forEach(d -> System.out.println("    " + d));

            // ── アプローチ④ Named JPQL Query（コンストラクタ式）────────────────
            System.out.println("\n[11] Named JPQL Query（SELECT NEW を orm.xml に外出し）全件");
            System.out.println("     使用: entityManager.createNamedQuery(\"User.findAllDtoJpql\", UserDto.class)");
            System.out.println("     定義: orm.xml の <named-query name=\"User.findAllDtoJpql\">");
            System.out.println("─────────────────────────────────────────");
            svc.findAllAsDtoByNamedJpqlQuery().forEach(d -> System.out.println("    " + d));

            System.out.println("\n[12] Named JPQL Query + setParameter（部署フィルタ）");
            System.out.println("─────────────────────────────────────────");
            svc.findByDepartmentAsDtoByNamedJpqlQuery("開発部")
               .forEach(d -> System.out.println("    " + d));

            System.out.println("\n============================================================");
            System.out.println(" チュートリアル終了");
            System.out.println("============================================================");
        };
    }
}
