package com.shinhan.fx.common;

import java.io.FileInputStream;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * DB 커넥션 팩토리.
 * db.properties 에서 접속정보를 읽어 DriverManager 로 커넥션을 생성한다.
 * (접속정보 하드코딩 금지 규칙 - db.properties 로 분리)
 *
 * 로드 우선순위:
 *   1) 실행 폴더(작업 디렉터리)의 db.properties  - jar 배포 시 외부 설정 수정용
 *   2) 클래스패스 리소스 /db.properties           - 개발 중 기본값
 */
public class DBConnection {

    private static final Properties PROPS = new Properties();
    private static boolean loaded = false;

    private DBConnection() {
    }

    /** db.properties 를 1회 로드한다. */
    private static synchronized void load() {
        if (loaded) {
            return;
        }
        // 1) 실행 폴더의 외부 파일 우선
        try (InputStream in = new FileInputStream("db.properties")) {
            PROPS.load(in);
            loaded = true;
        } catch (Exception ignore) {
            // 2) 클래스패스 리소스 fallback
            try (InputStream in = DBConnection.class.getResourceAsStream("/db.properties")) {
                if (in != null) {
                    PROPS.load(in);
                    loaded = true;
                }
            } catch (Exception ignore2) {
                // 아래에서 검증
            }
        }
        if (!loaded || PROPS.getProperty("db.url") == null) {
            throw new IllegalStateException(
                "db.properties 를 찾을 수 없습니다. 실행 폴더에 db.properties 가 있는지 확인하세요.");
        }
        // 드라이버 로드
        try {
            Class.forName(PROPS.getProperty("db.driver", "oracle.jdbc.driver.OracleDriver"));
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException(
                "JDBC 드라이버를 찾을 수 없습니다. lib/ojdbc8.jar 가 클래스패스에 있는지 확인하세요.", e);
        }
    }

    /** 새 커넥션을 생성해 반환한다. 호출자가 close 책임을 진다. */
    public static Connection getConnection() throws SQLException {
        load();
        return DriverManager.getConnection(
            PROPS.getProperty("db.url"),
            PROPS.getProperty("db.user"),
            PROPS.getProperty("db.password"));
    }

    /** 시작 시 DB 연결 가능 여부를 점검한다(SYSDATE 조회). */
    public static boolean testConnection() {
        try (Connection con = getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT SYSDATE FROM DUAL")) {
            return rs.next();
        } catch (Exception e) {
            System.out.println("[DB 연결 실패] " + e.getMessage());
            return false;
        }
    }

    /** 자원 정리 유틸 - null 안전 close. */
    public static void close(AutoCloseable... resources) {
        for (AutoCloseable r : resources) {
            if (r != null) {
                try {
                    r.close();
                } catch (Exception ignore) {
                }
            }
        }
    }

    /** 트랜잭션 롤백 - null 안전. */
    public static void rollback(Connection con) {
        if (con != null) {
            try {
                con.rollback();
            } catch (SQLException ignore) {
            }
        }
    }
}
