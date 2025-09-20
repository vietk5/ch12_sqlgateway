package murach.sql;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import javax.naming.InitialContext;
import javax.sql.DataSource;
import java.io.IOException;
import java.sql.*;

public class SqlGatewayServlet extends HttpServlet {

  @Override
  protected void doPost(HttpServletRequest request, HttpServletResponse response)
      throws ServletException, IOException {

    String sqlStatement = request.getParameter("sqlStatement");
    String sqlResult = "";

    if (sqlStatement == null || sqlStatement.trim().isEmpty()) {
      sqlResult = "<p>Please enter a SQL statement.</p>";
      writeBack(request, response, sqlStatement, sqlResult);
      return;
    }

    sqlStatement = sqlStatement.trim();

    try {
      DataSource ds = (DataSource) new InitialContext()
          .lookup("java:comp/env/jdbc/murach_email"); // context.xml cung cấp
      try (Connection conn = ds.getConnection();
           Statement stmt = conn.createStatement()) {

        if (sqlStatement.regionMatches(true, 0, "select", 0, 6)) {
          try (ResultSet rs = stmt.executeQuery(sqlStatement)) {
            sqlResult = SQLUtil.getHtmlTable(rs);
          }
        } else {
          int affected = stmt.executeUpdate(sqlStatement);
          sqlResult = affected == 0
              ? "<p>The statement executed successfully.</p>"
              : "<p>The statement executed successfully.<br>" + affected + " row(s) affected.</p>";
        }
      }
    } catch (Exception e) {
      sqlResult = "<p>Error executing the SQL statement: <br>" + e.getMessage() + "</p>";
    }

    writeBack(request, response, sqlStatement, sqlResult);
  }

  private void writeBack(HttpServletRequest request, HttpServletResponse response,
                         String sqlStatement, String sqlResult)
      throws ServletException, IOException {
    HttpSession session = request.getSession();
    session.setAttribute("sqlResult", sqlResult);
    session.setAttribute("sqlStatement", sqlStatement);
    getServletContext().getRequestDispatcher("/index.jsp").forward(request, response);
  }
}
