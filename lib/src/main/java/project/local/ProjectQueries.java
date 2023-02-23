package project.local;

/**
 * This Class Contains all the Queries which will be sent to DBConnector to
 * fetch results from employee database according to call made in index.jsp.
 * 
 * 
 * @return SQL Query String
 */

public class ProjectQueries {

        /**
         * Query to find department(s) with maximum ratio of average female salaries to
         * average men salaries
         * 
         * In this query first we have joined "employee", "salaries" and "dept_emp"
         * tables and found the average salaries of female employees for each department
         * which is stored in the table "T1" after that we did same process to find
         * average salaries for male employees for each department and stored the result
         * in table "T2". Next we joined both tables based on the "dept_no" and took the
         * ratio of average female to male salaries and than sorted in descending order
         * to find the maximum ratio. In the result of the query there will be two
         * columns "dept_no" and "ratio_of_average_female_to_male_Salary"
         * 
         * @return SQL Query String
         */

        public String query1() {
                return """
                                SELECT T1.dept_no,
                                      T1.Average_Female_Salary/T2.Average_male_Salary AS Ratio_of_Average_Female_to_Male_Salary
                                FROM
                                 (SELECT E.gender,
                                         DE.dept_no,
                                         AVG(S.salary) AS Average_Female_Salary
                                  FROM employees E,
                                       salaries S,
                                       dept_emp DE
                                  WHERE (E.emp_no = S.emp_no)
                                    AND (E.emp_no = DE.emp_no)
                                    AND E.gender = 'F'
                                  GROUP BY DE.dept_no,
                                           E.gender) AS T1
                                JOIN
                                 (SELECT E.gender,
                                         DE.dept_no,
                                         AVG(S.salary) AS Average_male_Salary
                                  FROM employees E,
                                       salaries S,
                                       dept_emp DE
                                  WHERE (E.emp_no = S.emp_no)
                                    AND (E.emp_no = DE.emp_no)
                                    AND E.gender = 'M'
                                  GROUP BY DE.dept_no,
                                           E.gender) AS T2 ON T1.dept_no = T2.dept_no
                                ORDER BY Ratio_of_Average_Female_to_Male_Salary DESC
                                LIMIT 1;
                                                """;
        }

        /**
         * Query to find manager(s) who holds office for the longest duration
         * 
         * To find the result we first Joined "employee" and "dept_manager" table and
         * used the inbuit MySQL function DATEDIFF to find the difference between
         * start_date and end_date for each emnployee inorder to find the number of days
         * they worked and than we sorted that result in descending order to get the
         * employee with longest duration. Output will contain three columns "emp_no",
         * "first_name", "last_name" and "Number_of_days_in_office".
         * 
         * @return SQL Query String
         */
        public String query2() {
                return """
                                SELECT E.emp_no,
                                       E.first_name,
                                       E.last_name,
                                       DATEDIFF(DM.to_date, DM.from_date) AS Number_of_Days_in_Office
                                 FROM employees AS E
                                 JOIN dept_manager AS DM ON E.emp_no = DM.emp_no
                                 ORDER BY Number_of_Days_in_Office DESC
                                 LIMIT 1;
                                         """;
        }

        /**
         * Query to find number of employees born in each decade and their
         * average salaries for each departments.
         * 
         * In order to get the result for this query we first Joined three tables
         * "employee", "dept_emp" and "salaries". After that we received the emp_no,
         * decade of birth for each employee by "CONCAT((YEAR(E.birth_date) -
         * YEAR(E.birth_date)%10),' to ', (YEAR(E.birth_date) - YEAR(E.birth_date)%10 +
         * 9)) AS Decade" and dept_no and salary and stored that result in Table "T"
         * after that in table "T" we used group by first on dept_no and after that
         * decade and found the average salaries for each department decade wise and
         * than sorted the result by dept_no and decade.
         * 
         * @return SQL Query String
         */
        public String query3() {
                return """
                                SELECT T.dept_no,
                                       T.Decade,
                                       Count(T.emp_no) AS Number_of_Employees_Born,
                                       FORMAT(AVG(salary), 2) AS Average_Salary
                                 FROM
                                  (SELECT E.emp_no,
                                          CONCAT((YEAR(E.birth_date) - YEAR(E.birth_date)%10),' to ', (YEAR(E.birth_date) - YEAR(E.birth_date)%10 + 9)) AS Decade,
                                          DE.dept_no,
                                          S.salary
                                   FROM employees AS E,
                                        dept_emp AS DE,
                                        salaries AS S
                                   WHERE E.emp_no = DE.emp_no
                                     AND E.emp_no = S.emp_no) AS T
                                 GROUP BY T.dept_no,
                                         T.decade
                                 ORDER BY T.dept_no,
                                         T.Decade;
                                         """;
        }

        /**
         * Query to find employees, who are female, born before Jan 1, 1990, makes more
         * than 80K annually and hold a manager position
         * 
         * In this query we first joined three tables "employee", "salaries" and
         * "titles" and after that applied the filters asked in the query in where
         * clause.
         * 
         * @return SQL Query String
         */
        public String query4() {
                return """
                                SELECT E.emp_no,
                                        E.first_name,
                                        E.last_name,
                                        E.birth_date,
                                        E.gender,
                                        S.salary,
                                        T.title
                                FROM employees AS E,
                                        salaries AS S,
                                        titles AS T
                                WHERE E.emp_no = S.emp_no
                                        AND E.emp_no = T.emp_no
                                        AND E.birth_date < '1990-01-01'
                                        AND E.gender = 'F'
                                        AND S.salary > 80000
                                        AND T.title = 'Manager'
                                        GROUP BY E.emp_no;
                                                """;
        }

        /**
         * Query to find 1 degree of separation between 2 given employees E1 and E2:
         * o 1 degree: E1 --> D1 <-- E2 (E1 and E2 work at department D1 at the same
         * time)
         * 
         * To find the result of this query first we received the record for employee
         * "E1" (in this case which is "10009") from "dept_emp" table named the received
         * table as "T" after that we joined this table with "dept_emp" based on
         * "dept_no" to get the employees who have same departments as employee "E1"
         * ("10009"). After that we compared "from_date" and "to_date" of received
         * employees with employee "E1". In the comparision we will only include those
         * employees who's "from_date" < E1's to_date and received employee's "to_date"
         * is greater than E1's "from_date". The result of this query will contain three
         * columns "E1", "Dept_no" and "E2".
         * 
         * 
         * @return SQL Query String
         */
        public String query5() {
                return """
                                SELECT T.emp_no AS E1,
                                      DE.dept_no,
                                      DE.emp_no AS E2
                                FROM dept_emp AS DE
                                JOIN
                                 (SELECT *
                                  FROM dept_emp AS DE
                                  WHERE DE.emp_no = 10009) AS T ON DE.dept_no = T.dept_no
                                AND T.emp_no<>DE.emp_no
                                WHERE DE.from_date<=T.to_date
                                 AND DE.to_date>= T.from_date
                                 AND DE.emp_no=11545
                                LIMIT 100;
                                        """;
        }

        /**
         * Query to Find 2 degrees of separation between 2 given employees E1 and E2:
         * o 2 degrees: E1 --> D1 <-- E3 --> D2 <-- E2 (E1 and E3 work at D1 at the same
         * time; E3 and E2 work at D2 at the same time)
         * 
         * In order to get the result of this query we first received the record for
         * employee "E1" (in this case it is "13141") and stored that result in
         * temporary table T after that we joined dept_emp table with that based on
         * "dept_no" to get employees who have same department as "E1" and After that we
         * compared "from_date" and "to_date" of received
         * employees with employee "E1". In the comparision we will only include those
         * employees who's "from_date" < E1's to_date and received employee's "to_date"
         * is greater than E1's "from_date". The result of this query will contain three
         * This process will provide "E3" columns in our final result. Now to get the
         * "E2" in our final result we Joined the dept_emp table further more two times.
         * When joined first time it will provide the another table T1 which contains
         * the "emp_no" same as "E3" but have differnt deparment and for the second time
         * to get out final result. To get our final result we joined the "dept_emp"
         * with table "T1" based on the the "dept_no" same as of the result of "T1" and
         * the time period will overlap with E1. and this till provide our final table
         * "T2" which is the output table and we selected following columns in the outpt
         * T2.E1, T2.D1, T2.E2 AS E3, T2.dept_no AS D2 and DE.emp_no AS E2.
         * 
         * @return SQL Query String
         */
        public String query6() {
                return """
                                SELECT T2.E1,
                                      T2.D1,
                                      T2.E2 AS E3,
                                      T2.dept_no AS D2,
                                      DE.emp_no AS E2
                                FROM
                                 (SELECT *
                                  FROM
                                    (SELECT T.emp_no AS E1,
                                            DE.dept_no AS D1,
                                            DE.emp_no AS E2,
                                            T.from_date AS E1_from_date,
                                            T.to_date AS E1_to_date,
                                            DE.from_date AS E2_from_date,
                                            DE.to_date AS E2_to_date
                                     FROM dept_emp AS DE
                                     JOIN
                                       (SELECT *
                                        FROM dept_emp AS DE
                                        WHERE DE.emp_no = 13141) AS T ON DE.dept_no = T.dept_no
                                     AND T.emp_no<>DE.emp_no
                                     WHERE DE.from_date<=T.to_date
                                       AND DE.to_date>= T.from_date) AS T1,
                                       dept_emp AS DE
                                  WHERE T1.E2 = DE.emp_no
                                    AND T1.D1<> DE.dept_no) AS T2,
                                    dept_emp AS DE
                                WHERE T2.E2 <> DE.emp_no
                                 AND T2.dept_no = DE.dept_no
                                 AND DE.from_date<=T2.to_date
                                 AND DE.to_date>= T2.from_date
                                 AND DE.from_date<=T2.E1_to_date
                                 AND DE.to_date>=T2.E1_from_date
                                 AND DE.emp_no = 13111
                                LIMIT 100;
                                        """;
        }
}
