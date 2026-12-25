-- ASSUMPTION: the database is the last line of defence against double bookings.
-- Two simultaneous requests can both see a table as free. This constraint makes
-- the second INSERT fail, whatever the application code does.

-- Lets a GiST index compare plain values (dining_table_id) with "=".
CREATE EXTENSION IF NOT EXISTS btree_gist;

-- tsrange includes the start and excludes the end, so back-to-back bookings are allowed.
ALTER TABLE reservation
    ADD CONSTRAINT reservation_no_overlap
    EXCLUDE USING gist (
        dining_table_id WITH =,
        tsrange(
            reservation_date + start_time,
            reservation_date + start_time + make_interval(mins => duration_minutes)
        ) WITH &&
    )
    WHERE (status = 'CONFIRMED');
