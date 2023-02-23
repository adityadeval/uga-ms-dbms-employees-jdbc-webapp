# Employees Database Query Web App (Java, JDBC, MySQL)

***Employees Query App*** is a Java web application that runs six analytic SQL queries on the MySQL Employees sample database (about 4 million records in six tables) and shows each result as a table in the browser. The queries range from salary ratios per department to finding how two employees are connected through the departments they worked in at the same time.

- **Course:** CSCI 6370 Database Management, University of Georgia (UGA), Spring 2023 (Project 2: SQL programming in Java with JDBC and MySQL), part of my M.S. in Computer Science
- **Stack:** Java 17, JDBC (MySQL Connector/J), MySQL 8, Jakarta Servlet and JSP on Jetty (Gretty plugin), Gradle, HTML, CSS, JavaScript
- **Team:** three people

## Features

- **Six predefined queries**, one button each, on 300,024 employees, 2.8 million salary records and 331,603 department assignments.
- **One generic result view:** the servlet reads column names and rows from the JDBC result set, so the same page renders any query.
- **Result window:** a loading overlay while the query runs, the result in a modal table, a message when no row satisfies the query, and a button that reopens the last result.
- **Row limit:** the separation queries return at most 100 rows.
- **No credentials in the code:** host, port, database, user and password come from environment variables.

## Screenshots

Results below come from the full Employees sample database.

| | |
|---|---|
| ![Start page](docs/screenshots/01-home.png)<br>Start page: one button per query | ![Query 1](docs/screenshots/02-query-1-salary-ratio.png)<br>Query 1: department with the highest female-to-male salary ratio |
| ![Query 3](docs/screenshots/03-query-3-decades.png)<br>Query 3: employees per birth decade and their average salary, by department | ![Query 4](docs/screenshots/04-query-4-managers.png)<br>Query 4: female managers born before 1990 earning more than 80,000 |
| ![Query 5](docs/screenshots/05-query-5-one-degree.png)<br>Query 5: one degree of separation between two employees | ![Query 6](docs/screenshots/06-query-6-two-degrees.png)<br>Query 6: two degrees of separation, first rows of the result |

## The queries

| # | Question | How the SQL answers it |
|---|---|---|
| 1 | Which department has the highest ratio of average female salary to average male salary? | Two derived tables (average salary per department for each gender) joined on the department, ordered by the ratio. |
| 2 | Which manager held office for the longest time? | `DATEDIFF` over the manager assignments, joined with the employee names. |
| 3 | For each department, how many employees were born in each decade, and what is their average salary? | The decade is computed from the birth year, then grouped by department and decade. |
| 4 | Which female employees were born before 1 January 1990, earn more than 80,000 a year and hold the title Manager? | A join of employees, salaries and titles with the four filters. |
| 5 | One degree of separation: did employees E1 and E2 work in the same department at the same time? | A self-join of the department assignments with a date-overlap test. |
| 6 | Two degrees of separation: is there an employee E3 who worked with E1 in one department and with E2 in another? | Three joins of the department assignments, described below. |

### Query 6: two degrees of separation

```mermaid
flowchart LR
    E1["E1"] -- "works in" --> D1["Department D1"]
    E3["E3"] -- "works in, same time as E1" --> D1
    E3 -- "works in" --> D2["Department D2"]
    E2["E2"] -- "works in, same time as E3" --> D2
```

The query builds the chain in three stages, each a derived table over `dept_emp` (331,603 rows):

1. **Colleagues of E1.** Take E1's department assignments, then every other employee in the same department whose period overlaps E1's period. These are the candidates for E3.
2. **Other departments of each candidate.** Join the candidates with their own assignments in a department other than D1. This gives D2 and the candidate's period there.
3. **Reach E2.** Join with E2's assignments in D2 and keep the rows where E2's period overlaps the candidate's period in D2. The query also requires E2's period to overlap E1's period in D1.

Two periods overlap when each one starts before the other ends: `a.from_date <= b.to_date AND a.to_date >= b.from_date`.

For employees 13141 and 13111 the query finds 2,326 such chains and returns the first 100, for example 13141 and 10529 in department d004, then 10529 and 13111 in department d005.

## Architecture

```mermaid
flowchart LR
    B["Browser<br/>index.jsp: one button per query"] -- "POST /dbms/ (query = Query N)" --> S["IndexServlet"]
    S --> Q["ProjectQueries<br/>the six SQL statements"]
    S --> C["DBConnector<br/>JDBC connection from<br/>environment variables"]
    C --> M[("MySQL<br/>employees database")]
    S -- "columns and rows as request attributes" --> B
```

| File | Role |
|---|---|
| `lib/src/main/java/project/local/ProjectQueries.java` | The six SQL statements, each documented. |
| `lib/src/main/java/project/local/DBConnector.java` | Opens the JDBC connection and runs a statement. |
| `lib/src/main/java/project/local/IndexServlet.java` | Handles the form post, runs the chosen query, passes columns and rows to the page. |
| `lib/src/main/webapp/index.jsp` | The page: query list, buttons, result window. |
| `lib/build.gradle` | Build, WAR packaging and the embedded Jetty server (Gretty). |

## Run it

Needs Java 17 and MySQL 8. The Gradle wrapper downloads Gradle 7.6.

1. Load the Employees sample database into MySQL, following <https://dev.mysql.com/doc/employee/en/>:

   ```bash
   mysql -u root -p < employees.sql
   ```

2. Set the connection values (see `.env.example`):

   ```bash
   export DB_USER=root
   export DB_PASS=your-password
   export DB_HOST=localhost
   export DB_PORT=3306
   export DB_NAME=employees
   ```

3. Query 4 needs MySQL's `ONLY_FULL_GROUP_BY` mode switched off:

   ```sql
   SET GLOBAL sql_mode=(SELECT REPLACE(@@sql_mode,'ONLY_FULL_GROUP_BY',''));
   ```

4. Build and start the server:

   ```bash
   ./gradlew build
   ./gradlew appRun
   ```

5. Open <http://localhost:8080/dbms/index.jsp>.

## Key takeaways

- Building a long query in stages with derived tables, and checking each stage on its own before joining the next.
- Self-joins on a large table, and the date-overlap test for "at the same time".
- JDBC basics: prepared statements, result sets and result-set metadata, which let one servlet render any query.
- What `ONLY_FULL_GROUP_BY` enforces: every selected column must be aggregated or determined by the grouping columns.
- Keeping database credentials in the environment, out of the source code.

## Limits

- The employee numbers of queries 5 and 6 are fixed in the SQL. The page has no input fields for them.
- Query 4 groups by employee number alone, so it runs only with `ONLY_FULL_GROUP_BY` switched off.
- Query 2 uses the end date as stored. The sample data marks a current manager with the year 9999, so a current manager ranks first.
- Query 3 counts salary records, not distinct employees, because the count follows the join with the salaries.
- Every request opens a new database connection. There is no connection pool.
- The only automated test is a placeholder.
