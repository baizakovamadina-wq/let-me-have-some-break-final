--
-- PostgreSQL database dump
--

\restrict iNu5S0JSPZODDRkpcNvEMhHE8d9hLjWxMjQ5CxzuseJ3VG1lWQydOjMoQS6Mde9

-- Dumped from database version 16.16 (Debian 16.16-1.pgdg13+1)
-- Dumped by pg_dump version 16.16 (Debian 16.16-1.pgdg13+1)

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- Name: absence_entries; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.absence_entries (
    request_id bigint NOT NULL,
    days integer NOT NULL,
    department character varying(255),
    employee_id bigint NOT NULL,
    employee_name character varying(255),
    end_date date,
    reason character varying(255),
    start_date date,
    status character varying(255),
    updated_at timestamp(6) without time zone,
    version bigint
);


--
-- Name: calendar_employees; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.calendar_employees (
    employee_id bigint NOT NULL,
    department character varying(255),
    full_name character varying(255),
    hire_date date,
    manager_id bigint,
    "position" character varying(255),
    role character varying(255)
);


--
-- Name: absence_entries absence_entries_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.absence_entries
    ADD CONSTRAINT absence_entries_pkey PRIMARY KEY (request_id);


--
-- Name: calendar_employees calendar_employees_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.calendar_employees
    ADD CONSTRAINT calendar_employees_pkey PRIMARY KEY (employee_id);


--
-- Name: idx_absence_dates; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_absence_dates ON public.absence_entries USING btree (start_date, end_date);


--
-- Name: idx_absence_employee; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_absence_employee ON public.absence_entries USING btree (employee_id);


--
-- PostgreSQL database dump complete
--

\unrestrict iNu5S0JSPZODDRkpcNvEMhHE8d9hLjWxMjQ5CxzuseJ3VG1lWQydOjMoQS6Mde9

