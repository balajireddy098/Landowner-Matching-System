package com.landowner.backend;

import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.JdbcTemplate;
import java.util.List;
import java.util.Optional;

@Repository
public class LandRecordRepository {

    private final JdbcTemplate jdbc;

    public LandRecordRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<LandRecord> findAll() {

        return jdbc.query(
            "SELECT record_id, owner_name, father_name, village "
            + "FROM land_records ORDER BY record_id",

            (rs, rowNum) -> new LandRecord(
                rs.getString("record_id"),
                rs.getString("owner_name"),
                rs.getString("father_name"),
                rs.getString("village")
            )
        );
    }

    public Optional<LandRecord> findById(String recordId) {

        return jdbc.query(
            "SELECT record_id, owner_name, father_name, village "
            + "FROM land_records WHERE record_id = ?",

            (rs, rowNum) -> new LandRecord(
                rs.getString("record_id"),
                rs.getString("owner_name"),
                rs.getString("father_name"),
                rs.getString("village")
            ),

            recordId
        ).stream().findFirst();
    }

    public void save(LandRecord record) {

        jdbc.update(
            "INSERT INTO land_records "
            + "(record_id, owner_name, father_name, village) "
            + "VALUES (?, ?, ?, ?)",

            record.record_id(),
            record.owner_name(),
            record.father_name(),
            record.village()
        );
    }

    public List<LandRecord> findUnreviewedRecords(String recordId) {

        return jdbc.query(
            """
            SELECT record_id, owner_name, father_name, village
            FROM land_records r
            WHERE r.record_id <> ?
            AND NOT EXISTS (
                SELECT 1
                FROM audit_logs a
                WHERE
                    (a.record_id_1 = ? AND a.record_id_2 = r.record_id)
                    OR
                    (a.record_id_2 = ? AND a.record_id_1 = r.record_id)
            )
            ORDER BY record_id
            """,
            (rs, rowNum) -> new LandRecord(
                rs.getString("record_id"),
                rs.getString("owner_name"),
                rs.getString("father_name"),
                rs.getString("village")
            ),
            recordId, recordId, recordId
        );
    }
}