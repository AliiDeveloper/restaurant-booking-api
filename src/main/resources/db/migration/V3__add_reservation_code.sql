-- The code identifies a reservation outside the application. The ids are 1, 2, 3...,
-- so with them anybody could guess the address of somebody else's reservation.
-- The default also gives a different code to each reservation that already exists.
ALTER TABLE reservation
    ADD COLUMN code UUID NOT NULL DEFAULT gen_random_uuid() UNIQUE;
