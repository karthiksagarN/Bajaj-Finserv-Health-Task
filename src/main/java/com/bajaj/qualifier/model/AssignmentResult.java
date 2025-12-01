package com.bajaj.qualifier.model;

public class AssignmentResult {

    private String sqlQuery;

    public AssignmentResult(String sqlQuery) {
        this.sqlQuery = sqlQuery;
    }

    public String getSqlQuery() {
        return sqlQuery;
    }

    public void setSqlQuery(String sqlQuery) {
        this.sqlQuery = sqlQuery;
    }

    @Override
    public String toString() {
        return "AssignmentResult{" +
                "sqlQuery='" + sqlQuery + '\'' +
                '}';
    }
}
