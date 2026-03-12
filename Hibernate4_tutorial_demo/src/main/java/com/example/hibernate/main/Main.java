package com.example.hibernate.main;

import com.example.hibernate.dto.UserDto;
import com.example.hibernate.entity.User;
import com.example.hibernate.service.UserService;
import org.springframework.context.ApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;

import java.util.List;

/**
 * ============================================================
 * Main クラス - チュートリアルのエントリーポイント
 * ============================================================
 * 実行順序:
 *   1. Spring DIコンテナ（ApplicationContext）を起動
 *   2. applicationContext.xml を読み込んでBeanを初期化
 *      → LocalSessionFactoryBean が SessionFactory を生成
 *      → hibernate.cfg.xml が読み込まれる
 *      → hbm2ddl.auto=create-drop により users テーブルが作成される
 *   3. UserService を取得して各メソッドを実行
 *   4. 結果をコンソールに出力
 * ============================================================
 */
public class Main {

    public static void main(String[] args) {

        System.out.println("============================================================");
        System.out.println(" Hibernate4 + Spring4 AliasToBeanResultTransformer チュートリアル");
        System.out.println("============================================================");

        // ─────────────────────────────────────────────────────────
        // Spring DIコンテナの起動
        // ─────────────────────────────────────────────────────────
        // ClassPathXmlApplicationContext:
        //   クラスパス上の XML ファイルから ApplicationContext を生成するクラス。
        //   引数に渡したXMLを解析してBeanを初期化・登録する。
        //   この時点で SessionFactory の生成や DDL実行（create-drop）も走る。
        ApplicationContext context =
                new ClassPathXmlApplicationContext("applicationContext.xml");

        // ─────────────────────────────────────────────────────────
        // UserService の取得（DIコンテナからBeanを取得）
        // ─────────────────────────────────────────────────────────
        // getBean() でBeanを取得。型を渡すとキャスト不要。
        // 実際には UserServiceImpl のプロキシが返る（@Transactionalのため）
        UserService userService = context.getBean(UserService.class);

        // ─────────────────────────────────────────────────────────
        // テストデータの投入
        // ─────────────────────────────────────────────────────────
        System.out.println("\n[1] テストデータを投入します...");
        userService.initTestData();
        System.out.println("    → 6件のユーザーを INSERT しました。");

        // =========================================================
        // 通常のHQL（エンティティとして取得）
        // =========================================================
        System.out.println("\n[2] 通常のHQL（Entity として全件取得）");
        System.out.println("    使用: session.createQuery(\"FROM User\").list()");
        System.out.println("─────────────────────────────────────────");
        List<User> users = userService.findAll();
        for (User u : users) {
            System.out.println("    " + u);
        }

        // =========================================================
        // ★★★ AliasToBeanResultTransformer で DTO 取得（HQL）★★★
        // =========================================================
        System.out.println("\n[3] AliasToBeanResultTransformer（HQL → DTO 変換）");
        System.out.println("    使用: query.setResultTransformer(new AliasToBeanResultTransformer(UserDto.class))");
        System.out.println("─────────────────────────────────────────");
        List<UserDto> dtos = userService.findAllAsDto();
        for (UserDto dto : dtos) {
            System.out.println("    " + dto);
        }

        // =========================================================
        // パラメータバインディング + AliasToBeanResultTransformer
        // =========================================================
        System.out.println("\n[4] 部署フィルタ + AliasToBeanResultTransformer");
        System.out.println("    使用: query.setParameter(\"department\", \"開発部\")");
        System.out.println("─────────────────────────────────────────");
        List<UserDto> devDtos = userService.findByDepartmentAsDto("開発部");
        System.out.println("    「開発部」のユーザー (" + devDtos.size() + "件):");
        for (UserDto dto : devDtos) {
            System.out.println("    " + dto);
        }

        // =========================================================
        // Native SQL + AliasToBeanResultTransformer
        // =========================================================
        System.out.println("\n[5] Native SQL + AliasToBeanResultTransformer");
        System.out.println("    使用: session.createSQLQuery(sql).setResultTransformer(...)");
        System.out.println("─────────────────────────────────────────");
        List<UserDto> nativeDtos = userService.findAllAsDtoByNativeSql();
        for (UserDto dto : nativeDtos) {
            System.out.println("    " + dto);
        }

        // =========================================================
        // ★★★ getNamedQuery() + AliasToBeanResultTransformer ★★★
        // =========================================================
        System.out.println("\n[6] getNamedQuery()（全件）+ AliasToBeanResultTransformer");
        System.out.println("    使用: session.getNamedQuery(\"User.findAllAsDto\")");
        System.out.println("    定義: User.hbm.xml の <query name=\"User.findAllAsDto\">");
        System.out.println("─────────────────────────────────────────");
        List<UserDto> namedDtos = userService.findAllAsDtoByNamedQuery();
        for (UserDto dto : namedDtos) {
            System.out.println("    " + dto);
        }

        System.out.println("\n[7] getNamedQuery()（部署フィルタ）+ setParameter()");
        System.out.println("    使用: session.getNamedQuery(\"User.findByDepartmentAsDto\")");
        System.out.println("─────────────────────────────────────────");
        List<UserDto> namedDevDtos = userService.findByDepartmentAsDtoByNamedQuery("営業部");
        System.out.println("    「営業部」のユーザー (" + namedDevDtos.size() + "件):");
        for (UserDto dto : namedDevDtos) {
            System.out.println("    " + dto);
        }

        System.out.println("\n============================================================");
        System.out.println(" チュートリアル終了");
        System.out.println("============================================================");

        // ─────────────────────────────────────────────────────────
        // DIコンテナを閉じる
        // ─────────────────────────────────────────────────────────
        // hbm2ddl.auto=create-drop のため、close()時に
        // DROP TABLE が実行される
        ((ClassPathXmlApplicationContext) context).close();
    }
}
