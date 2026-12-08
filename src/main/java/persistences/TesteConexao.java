package persistences;


import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;

public class TesteConexao {

    public static void main(String[] args) {
        try (Connection conn = ConexaoDB.conectar()) {
            if (conn != null && !conn.isClosed()) {
                DatabaseMetaData metaData = conn.getMetaData();
                System.out.println("Ligação estabelecida com sucesso!");
                System.out.println("Base de dados: " + conn.getCatalog());
                System.out.println("Driver: " + metaData.getDriverName() + " " + metaData.getDriverVersion());
            }
        } catch (SQLException e) {
            System.err.println("Falha ao ligar à base de dados:");
            System.err.println("Mensagem: " + e.getMessage());
            System.err.println("Código de erro SQL: " + e.getErrorCode());
            e.printStackTrace();
        }
    }
}