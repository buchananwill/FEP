--
-- PostgreSQL database dump
--

-- Dumped from database version 16.0
-- Dumped by pg_dump version 16.0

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

--
-- Name: future_education_paradigm; Type: DATABASE; Schema: -; Owner: postgres
--

CREATE DATABASE future_education_paradigm WITH TEMPLATE = template0 ENCODING = 'UTF8' LOCALE_PROVIDER = libc LOCALE = 'English_United Kingdom.1252';


ALTER DATABASE future_education_paradigm OWNER TO postgres;

\connect future_education_paradigm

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

--
-- Name: create_classification_view(text, text, text); Type: FUNCTION; Schema: public; Owner: postgres
--

CREATE FUNCTION public.create_classification_view(related_entity text, source_table text, classified_entity text) RETURNS void
    LANGUAGE plpgsql
    AS $$
BEGIN
    EXECUTE format('
        CREATE VIEW %I_to_%I_classification AS
            SELECT
                %I_id as id,
                STRING_AGG(%I_id::text, '','' ORDER BY %I_id) AS %I_subset,
                DENSE_RANK() OVER (ORDER BY STRING_AGG(%I_id::text, '','' ORDER BY %I_id)) AS %I_to_%I_class
            FROM
                %I
            GROUP BY
                %I_id;
    ',
                   classified_entity,
                   related_entity,
                   classified_entity,
                   related_entity,
                   related_entity,
                   related_entity,
                   related_entity,
                   related_entity,
                   classified_entity,
                   related_entity,
                   source_table,
                   classified_entity
            );
END;
$$;


ALTER FUNCTION public.create_classification_view(related_entity text, source_table text, classified_entity text) OWNER TO postgres;

--
-- Name: create_suitability_view(text, text, text); Type: FUNCTION; Schema: public; Owner: postgres
--

CREATE FUNCTION public.create_suitability_view(suitability_table text, resource_entity text, role_entity_type text) RETURNS void
    LANGUAGE plpgsql
    AS $$
BEGIN
    EXECUTE format('
        CREATE VIEW work_task_type_to_%I_suitability_view AS
            SELECT
                wtt_rv.work_task_type_id,
                rt_wtt_s.%I_id,
                rt_wtt_s.rating,
                rt_wtt_s.%I_id
            FROM
                work_task_to_resource_view wtt_rv
            JOIN
                %I rt ON wtt_rv.%I_id = rt.id
            JOIN
                %I rt_wtt_s
                    ON rt.id = rt_wtt_s.%I_id
                    AND wtt_rv.work_task_type_id = rt_wtt_s.work_task_type_id
            JOIN
                %I r ON r.id = rt_wtt_s.%I_id
            WHERE
                rt_wtt_s.rating > 0;
    ',
                   role_entity_type,
                   resource_entity,
                   role_entity_type,
                   role_entity_type,
                   role_entity_type,
                   suitability_table,
                   role_entity_type,
                   resource_entity,
                   resource_entity
            );
END;
$$;


ALTER FUNCTION public.create_suitability_view(suitability_table text, resource_entity text, role_entity_type text) OWNER TO postgres;

SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- Name: asset; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.asset (
    id bigint NOT NULL,
    asset_code character varying(255),
    name character varying(255),
    owner_id bigint,
    type_id bigint
);


ALTER TABLE public.asset OWNER TO postgres;

--
-- Name: asset_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.asset_aud (
    id bigint NOT NULL,
    rev integer NOT NULL,
    revtype smallint,
    asset_code character varying(255),
    name character varying(255),
    owner_id bigint,
    type_id bigint
);


ALTER TABLE public.asset_aud OWNER TO postgres;

--
-- Name: asset_classification_item; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.asset_classification_item (
    id bigint NOT NULL,
    asset_id bigint NOT NULL,
    task_type_classification_id bigint NOT NULL
);


ALTER TABLE public.asset_classification_item OWNER TO postgres;

--
-- Name: asset_classification_item_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.asset_classification_item_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.asset_classification_item_seq OWNER TO postgres;

--
-- Name: asset_closure; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.asset_closure (
    id bigint NOT NULL,
    depth integer NOT NULL,
    weighting real NOT NULL,
    child_id bigint NOT NULL,
    parent_id bigint NOT NULL
);


ALTER TABLE public.asset_closure OWNER TO postgres;

--
-- Name: asset_closure_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.asset_closure_aud (
    id bigint NOT NULL,
    rev integer NOT NULL,
    revtype smallint,
    depth integer,
    weighting real,
    child_id bigint,
    parent_id bigint
);


ALTER TABLE public.asset_closure_aud OWNER TO postgres;

--
-- Name: asset_closure_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.asset_closure_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.asset_closure_seq OWNER TO postgres;

--
-- Name: asset_role; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.asset_role (
    id bigint NOT NULL,
    name character varying(255),
    asset_id bigint,
    type_id bigint
);


ALTER TABLE public.asset_role OWNER TO postgres;

--
-- Name: asset_role_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.asset_role_aud (
    id bigint NOT NULL,
    rev integer NOT NULL,
    revtype smallint,
    name character varying(255),
    asset_id bigint,
    type_id bigint
);


ALTER TABLE public.asset_role_aud OWNER TO postgres;

--
-- Name: asset_role_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.asset_role_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.asset_role_seq OWNER TO postgres;

--
-- Name: asset_role_type; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.asset_role_type (
    id bigint NOT NULL,
    name character varying(255)
);


ALTER TABLE public.asset_role_type OWNER TO postgres;

--
-- Name: asset_role_type_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.asset_role_type_aud (
    id bigint NOT NULL,
    rev integer NOT NULL,
    revtype smallint,
    name character varying(255)
);


ALTER TABLE public.asset_role_type_aud OWNER TO postgres;

--
-- Name: asset_role_type_closure; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.asset_role_type_closure (
    id bigint NOT NULL,
    depth integer NOT NULL,
    weighting real NOT NULL,
    child_id bigint NOT NULL,
    parent_id bigint NOT NULL
);


ALTER TABLE public.asset_role_type_closure OWNER TO postgres;

--
-- Name: asset_role_type_closure_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.asset_role_type_closure_aud (
    id bigint NOT NULL,
    rev integer NOT NULL,
    revtype smallint,
    depth integer,
    weighting real,
    child_id bigint,
    parent_id bigint
);


ALTER TABLE public.asset_role_type_closure_aud OWNER TO postgres;

--
-- Name: asset_role_type_closure_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.asset_role_type_closure_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.asset_role_type_closure_seq OWNER TO postgres;

--
-- Name: asset_role_type_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.asset_role_type_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.asset_role_type_seq OWNER TO postgres;

--
-- Name: asset_role_work_task_suitability; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.asset_role_work_task_suitability (
    id bigint NOT NULL,
    rating real NOT NULL,
    asset_id bigint NOT NULL,
    asset_role_type_id bigint NOT NULL,
    work_task_type_id bigint NOT NULL
);


ALTER TABLE public.asset_role_work_task_suitability OWNER TO postgres;

--
-- Name: asset_role_work_task_suitability_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.asset_role_work_task_suitability_aud (
    id bigint NOT NULL,
    rev integer NOT NULL,
    revtype smallint,
    rating real,
    asset_id bigint,
    asset_role_type_id bigint,
    work_task_type_id bigint
);


ALTER TABLE public.asset_role_work_task_suitability_aud OWNER TO postgres;

--
-- Name: asset_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.asset_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.asset_seq OWNER TO postgres;

--
-- Name: resource_requirement_item; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.resource_requirement_item (
    id bigint NOT NULL,
    number_required integer NOT NULL,
    asset_role_type_id bigint,
    provider_role_type_id bigint,
    work_task_type_resource_requirement_id bigint NOT NULL
);


ALTER TABLE public.resource_requirement_item OWNER TO postgres;

--
-- Name: work_task_type; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.work_task_type (
    id bigint NOT NULL,
    duration_in_cycle_subspans integer NOT NULL,
    duration_in_minutes integer,
    name character varying(255),
    short_code character varying(2),
    knowledge_domain_id bigint,
    knowledge_level_id bigint,
    validation_type_id bigint,
    work_task_type_resource_requirement_id bigint
);


ALTER TABLE public.work_task_type OWNER TO postgres;

--
-- Name: work_task_type_resource_requirement; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.work_task_type_resource_requirement (
    id bigint NOT NULL
);


ALTER TABLE public.work_task_type_resource_requirement OWNER TO postgres;

--
-- Name: work_task_to_resource_view; Type: VIEW; Schema: public; Owner: postgres
--

CREATE VIEW public.work_task_to_resource_view AS
 SELECT wtt.id AS work_task_type_id,
    rri.provider_role_type_id,
    rri.asset_role_type_id,
    rri.number_required
   FROM ((public.work_task_type wtt
     JOIN public.work_task_type_resource_requirement wtt_rr ON ((wtt.work_task_type_resource_requirement_id = wtt_rr.id)))
     JOIN public.resource_requirement_item rri ON ((wtt_rr.id = rri.work_task_type_resource_requirement_id)));


ALTER VIEW public.work_task_to_resource_view OWNER TO postgres;

--
-- Name: work_task_type_to_asset_role_type_suitability_view; Type: VIEW; Schema: public; Owner: postgres
--

CREATE VIEW public.work_task_type_to_asset_role_type_suitability_view AS
 SELECT wtt_rv.work_task_type_id,
    rt_wtt_s.asset_id,
    rt_wtt_s.rating,
    rt_wtt_s.asset_role_type_id
   FROM (((public.work_task_to_resource_view wtt_rv
     JOIN public.asset_role_type rt ON ((wtt_rv.asset_role_type_id = rt.id)))
     JOIN public.asset_role_work_task_suitability rt_wtt_s ON (((rt.id = rt_wtt_s.asset_role_type_id) AND (wtt_rv.work_task_type_id = rt_wtt_s.work_task_type_id))))
     JOIN public.asset r ON ((r.id = rt_wtt_s.asset_id)))
  WHERE (rt_wtt_s.rating > (0)::double precision);


ALTER VIEW public.work_task_type_to_asset_role_type_suitability_view OWNER TO postgres;

--
-- Name: asset_to_work_task_type_classification; Type: VIEW; Schema: public; Owner: postgres
--

CREATE VIEW public.asset_to_work_task_type_classification AS
 SELECT asset_id AS id,
    string_agg((work_task_type_id)::text, ','::text ORDER BY work_task_type_id) AS work_task_type_subset,
    dense_rank() OVER (ORDER BY (string_agg((work_task_type_id)::text, ','::text ORDER BY work_task_type_id))) AS asset_to_work_task_type_class
   FROM public.work_task_type_to_asset_role_type_suitability_view
  GROUP BY asset_id;


ALTER VIEW public.asset_to_work_task_type_classification OWNER TO postgres;

--
-- Name: asset_type; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.asset_type (
    id bigint NOT NULL,
    is_moveable boolean,
    name character varying(255)
);


ALTER TABLE public.asset_type OWNER TO postgres;

--
-- Name: asset_type_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.asset_type_aud (
    id bigint NOT NULL,
    rev integer NOT NULL,
    revtype smallint,
    is_moveable boolean,
    name character varying(255)
);


ALTER TABLE public.asset_type_aud OWNER TO postgres;

--
-- Name: asset_type_closure; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.asset_type_closure (
    id bigint NOT NULL,
    depth integer NOT NULL,
    weighting real NOT NULL,
    child_id bigint NOT NULL,
    parent_id bigint NOT NULL
);


ALTER TABLE public.asset_type_closure OWNER TO postgres;

--
-- Name: asset_type_closure_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.asset_type_closure_aud (
    id bigint NOT NULL,
    rev integer NOT NULL,
    revtype smallint,
    depth integer,
    weighting real,
    child_id bigint,
    parent_id bigint
);


ALTER TABLE public.asset_type_closure_aud OWNER TO postgres;

--
-- Name: asset_type_closure_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.asset_type_closure_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.asset_type_closure_seq OWNER TO postgres;

--
-- Name: asset_type_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.asset_type_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.asset_type_seq OWNER TO postgres;

--
-- Name: bandwidth_feasibility_layer; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.bandwidth_feasibility_layer (
    id bigint NOT NULL,
    layer_ordinal integer NOT NULL,
    task_type_classification_feasibility_id bigint NOT NULL
);


ALTER TABLE public.bandwidth_feasibility_layer OWNER TO postgres;

--
-- Name: bandwidth_feasibility_layer_item; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.bandwidth_feasibility_layer_item (
    id bigint NOT NULL,
    bandwidth_feasibility_layer_id bigint NOT NULL,
    task_type_classification_id bigint
);


ALTER TABLE public.bandwidth_feasibility_layer_item OWNER TO postgres;

--
-- Name: bandwidth_feasibility_layer_item_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.bandwidth_feasibility_layer_item_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.bandwidth_feasibility_layer_item_seq OWNER TO postgres;

--
-- Name: bandwidth_feasibility_layer_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.bandwidth_feasibility_layer_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.bandwidth_feasibility_layer_seq OWNER TO postgres;

--
-- Name: build_metric; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.build_metric (
    id uuid NOT NULL,
    final_state character varying(255) NOT NULL,
    total_auctions integer NOT NULL,
    schedule_id bigint NOT NULL,
    CONSTRAINT build_metric_final_state_check CHECK (((final_state)::text = ANY (ARRAY[('INITIALISED'::character varying)::text, ('READY_TO_CALL'::character varying)::text, ('SUCCESS'::character varying)::text, ('FAILURE'::character varying)::text, ('TREE_FAILURE'::character varying)::text, ('COMPLETE_NULL'::character varying)::text])))
);


ALTER TABLE public.build_metric OWNER TO postgres;

--
-- Name: calendar; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.calendar (
    id uuid NOT NULL,
    owner_role_id bigint
);


ALTER TABLE public.calendar OWNER TO postgres;

--
-- Name: calendar_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.calendar_aud (
    id uuid NOT NULL,
    rev integer NOT NULL,
    revtype smallint,
    owner_role_id bigint
);


ALTER TABLE public.calendar_aud OWNER TO postgres;

--
-- Name: carousel; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.carousel (
    id uuid NOT NULL,
    carousel_ordinal integer,
    name character varying(255),
    carousel_group_id uuid NOT NULL,
    work_schema_node_id bigint
);


ALTER TABLE public.carousel OWNER TO postgres;

--
-- Name: carousel_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.carousel_aud (
    id uuid NOT NULL,
    rev integer NOT NULL,
    revtype smallint,
    carousel_ordinal integer,
    name character varying(255),
    carousel_group_id uuid,
    work_schema_node_id bigint
);


ALTER TABLE public.carousel_aud OWNER TO postgres;

--
-- Name: carousel_group; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.carousel_group (
    id uuid NOT NULL,
    name character varying(255),
    knowledge_level_id bigint,
    work_schema_node_id bigint
);


ALTER TABLE public.carousel_group OWNER TO postgres;

--
-- Name: carousel_group_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.carousel_group_aud (
    id uuid NOT NULL,
    rev integer NOT NULL,
    revtype smallint,
    name character varying(255),
    knowledge_level_id bigint,
    work_schema_node_id bigint
);


ALTER TABLE public.carousel_group_aud OWNER TO postgres;

--
-- Name: carousel_group_option; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.carousel_group_option (
    id bigint NOT NULL,
    carousel_group_id uuid NOT NULL,
    work_project_series_schema_id uuid NOT NULL
);


ALTER TABLE public.carousel_group_option OWNER TO postgres;

--
-- Name: carousel_group_option_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.carousel_group_option_aud (
    id bigint NOT NULL,
    rev integer NOT NULL,
    revtype smallint,
    carousel_group_id uuid,
    work_project_series_schema_id uuid
);


ALTER TABLE public.carousel_group_option_aud OWNER TO postgres;

--
-- Name: carousel_group_option_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.carousel_group_option_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.carousel_group_option_seq OWNER TO postgres;

--
-- Name: carousel_option; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.carousel_option (
    id bigint NOT NULL,
    carousel_id uuid NOT NULL,
    work_schema_node_id bigint,
    work_project_series_schema_id uuid NOT NULL
);


ALTER TABLE public.carousel_option OWNER TO postgres;

--
-- Name: carousel_option_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.carousel_option_aud (
    id bigint NOT NULL,
    rev integer NOT NULL,
    revtype smallint,
    carousel_id uuid,
    workprojectseriesschema_id uuid,
    work_schema_node_id bigint,
    work_project_series_schema_id uuid
);


ALTER TABLE public.carousel_option_aud OWNER TO postgres;

--
-- Name: carousel_option_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.carousel_option_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.carousel_option_seq OWNER TO postgres;

--
-- Name: carousel_order; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.carousel_order (
    id uuid NOT NULL,
    carousel_group_id uuid,
    user_role_id bigint
);


ALTER TABLE public.carousel_order OWNER TO postgres;

--
-- Name: carousel_order_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.carousel_order_aud (
    id uuid NOT NULL,
    rev integer NOT NULL,
    revtype smallint,
    carousel_group_id uuid,
    user_role_id bigint
);


ALTER TABLE public.carousel_order_aud OWNER TO postgres;

--
-- Name: carousel_order_item; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.carousel_order_item (
    id bigint NOT NULL,
    active boolean,
    preference_position integer,
    assigned_carousel_option_id bigint,
    carousel_order_id uuid,
    work_project_series_schema_id uuid
);


ALTER TABLE public.carousel_order_item OWNER TO postgres;

--
-- Name: carousel_order_item_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.carousel_order_item_aud (
    id bigint NOT NULL,
    rev integer NOT NULL,
    revtype smallint,
    active boolean,
    preference_position integer,
    assigned_carousel_option_id bigint,
    carousel_order_id uuid,
    work_project_series_schema_id uuid
);


ALTER TABLE public.carousel_order_item_aud OWNER TO postgres;

--
-- Name: carousel_order_item_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.carousel_order_item_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.carousel_order_item_seq OWNER TO postgres;

--
-- Name: cycle; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.cycle (
    id bigint NOT NULL,
    max_group_size integer NOT NULL,
    cycle_day_zero smallint,
    cycle_length_in_weeks integer
);


ALTER TABLE public.cycle OWNER TO postgres;

--
-- Name: cycle_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.cycle_aud (
    id bigint NOT NULL,
    rev integer NOT NULL,
    revtype smallint,
    cycledayzero smallint,
    cyclelengthinweeks integer,
    max_group_size integer,
    cycle_day_zero smallint,
    cycle_length_in_weeks integer,
    CONSTRAINT cycle_aud_cycledayzero_check CHECK (((cycledayzero >= 0) AND (cycledayzero <= 6)))
);


ALTER TABLE public.cycle_aud OWNER TO postgres;

--
-- Name: cycle_layer; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.cycle_layer (
    id bigint NOT NULL,
    cycle_id bigint
);


ALTER TABLE public.cycle_layer OWNER TO postgres;

--
-- Name: cycle_layer_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.cycle_layer_aud (
    id bigint NOT NULL,
    rev integer NOT NULL,
    revtype smallint,
    cycle_id bigint
);


ALTER TABLE public.cycle_layer_aud OWNER TO postgres;

--
-- Name: cycle_layer_item; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.cycle_layer_item (
    id bigint NOT NULL,
    cycle_layer_id bigint NOT NULL,
    cycle_subspan_group_id uuid NOT NULL
);


ALTER TABLE public.cycle_layer_item OWNER TO postgres;

--
-- Name: cycle_layer_item_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.cycle_layer_item_aud (
    id bigint NOT NULL,
    rev integer NOT NULL,
    revtype smallint,
    cycle_layer_id bigint,
    cycle_subspan_group_id uuid
);


ALTER TABLE public.cycle_layer_item_aud OWNER TO postgres;

--
-- Name: cycle_layer_item_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.cycle_layer_item_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.cycle_layer_item_seq OWNER TO postgres;

--
-- Name: cycle_layer_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.cycle_layer_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.cycle_layer_seq OWNER TO postgres;

--
-- Name: cycle_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.cycle_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.cycle_seq OWNER TO postgres;

--
-- Name: cycle_subspan; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.cycle_subspan (
    id bigint NOT NULL,
    name character varying(255),
    zero_indexed_cycle_day integer NOT NULL,
    cycle_id bigint,
    timespan_id bigint NOT NULL,
    time_span_id bigint NOT NULL
);


ALTER TABLE public.cycle_subspan OWNER TO postgres;

--
-- Name: cycle_subspan_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.cycle_subspan_aud (
    id bigint NOT NULL,
    rev integer NOT NULL,
    revtype smallint,
    name character varying(255),
    zero_indexed_cycle_day integer,
    cycle_id bigint,
    timespan_id bigint,
    time_span_id bigint
);


ALTER TABLE public.cycle_subspan_aud OWNER TO postgres;

--
-- Name: cycle_subspan_group; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.cycle_subspan_group (
    id uuid NOT NULL,
    size integer NOT NULL
);


ALTER TABLE public.cycle_subspan_group OWNER TO postgres;

--
-- Name: cycle_subspan_group_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.cycle_subspan_group_aud (
    id uuid NOT NULL,
    rev integer NOT NULL,
    revtype smallint,
    size integer
);


ALTER TABLE public.cycle_subspan_group_aud OWNER TO postgres;

--
-- Name: cycle_subspan_group_snapshot; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.cycle_subspan_group_snapshot (
    id bigint NOT NULL,
    count integer,
    size integer,
    feasibility_report_id bigint,
    node_assignment_feasibility_id bigint,
    node_cycle_feasibility_id bigint,
    CONSTRAINT cycle_subspan_group_snapshot_check CHECK ((((((node_cycle_feasibility_id IS NOT NULL))::integer + ((node_assignment_feasibility_id IS NOT NULL))::integer) + ((feasibility_report_id IS NOT NULL))::integer) = 1))
);


ALTER TABLE public.cycle_subspan_group_snapshot OWNER TO postgres;

--
-- Name: cycle_subspan_group_snapshot_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.cycle_subspan_group_snapshot_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.cycle_subspan_group_snapshot_seq OWNER TO postgres;

--
-- Name: cycle_subspan_join; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.cycle_subspan_join (
    id bigint NOT NULL,
    join_ordinal integer NOT NULL,
    cycle_subspan_id bigint NOT NULL,
    cycle_subspan_group_id uuid NOT NULL
);


ALTER TABLE public.cycle_subspan_join OWNER TO postgres;

--
-- Name: cycle_subspan_join_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.cycle_subspan_join_aud (
    id bigint NOT NULL,
    rev integer NOT NULL,
    revtype smallint,
    join_ordinal integer,
    cycle_subspan_id bigint,
    cycle_subspan_group_id uuid
);


ALTER TABLE public.cycle_subspan_join_aud OWNER TO postgres;

--
-- Name: cycle_subspan_join_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.cycle_subspan_join_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.cycle_subspan_join_seq OWNER TO postgres;

--
-- Name: cycle_subspan_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.cycle_subspan_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.cycle_subspan_seq OWNER TO postgres;

--
-- Name: delivery_allocation; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.delivery_allocation (
    id bigint NOT NULL,
    count integer,
    size integer,
    work_project_series_schema_id uuid NOT NULL
);


ALTER TABLE public.delivery_allocation OWNER TO postgres;

--
-- Name: delivery_allocation_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.delivery_allocation_aud (
    id bigint NOT NULL,
    rev integer NOT NULL,
    revtype smallint,
    count integer,
    size integer,
    work_project_series_schema_id uuid,
    dimension_x integer,
    dimension_y integer
);


ALTER TABLE public.delivery_allocation_aud OWNER TO postgres;

--
-- Name: delivery_allocation_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.delivery_allocation_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.delivery_allocation_seq OWNER TO postgres;

--
-- Name: delivery_validation_type; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.delivery_validation_type (
    id bigint NOT NULL,
    name character varying(255)
);


ALTER TABLE public.delivery_validation_type OWNER TO postgres;

--
-- Name: delivery_validation_type_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.delivery_validation_type_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.delivery_validation_type_seq OWNER TO postgres;

--
-- Name: event; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.event (
    id uuid NOT NULL,
    creation_time timestamp(6) without time zone NOT NULL,
    description oid,
    name character varying(255),
    calendar_id uuid NOT NULL,
    event_reason_id bigint,
    schedule_id bigint,
    event_end timestamp without time zone,
    event_start timestamp without time zone
);


ALTER TABLE public.event OWNER TO postgres;

--
-- Name: event_attendance; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.event_attendance (
    id bigint NOT NULL,
    event_id uuid NOT NULL,
    party_id bigint NOT NULL
);


ALTER TABLE public.event_attendance OWNER TO postgres;

--
-- Name: event_attendance_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.event_attendance_aud (
    id bigint NOT NULL,
    rev integer NOT NULL,
    revtype smallint,
    event_id uuid,
    party_id bigint
);


ALTER TABLE public.event_attendance_aud OWNER TO postgres;

--
-- Name: event_attendance_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.event_attendance_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.event_attendance_seq OWNER TO postgres;

--
-- Name: event_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.event_aud (
    id uuid NOT NULL,
    rev integer NOT NULL,
    revtype smallint,
    creation_time timestamp(6) without time zone,
    description character varying,
    eventend timestamp(6) without time zone,
    eventstart timestamp(6) without time zone,
    name character varying(255),
    calendar_id uuid,
    event_reason_id bigint,
    schedule_id bigint,
    event_end timestamp without time zone,
    event_start timestamp without time zone
);


ALTER TABLE public.event_aud OWNER TO postgres;

--
-- Name: event_reason; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.event_reason (
    reason character(1),
    id bigint NOT NULL
);


ALTER TABLE public.event_reason OWNER TO postgres;

--
-- Name: event_reason_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.event_reason_aud (
    id bigint NOT NULL,
    rev integer NOT NULL,
    reason character(1),
    revtype smallint
);


ALTER TABLE public.event_reason_aud OWNER TO postgres;

--
-- Name: event_reason_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.event_reason_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.event_reason_seq OWNER TO postgres;

--
-- Name: feasibility_report; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.feasibility_report (
    id bigint NOT NULL,
    creation_time timestamp(6) without time zone NOT NULL,
    cycle_subspan_count_snapshot integer NOT NULL,
    report_status character varying(255) NOT NULL,
    cycle_id bigint NOT NULL,
    CONSTRAINT feasibility_report_report_status_check CHECK (((report_status)::text = ANY (ARRAY[('PENDING'::character varying)::text, ('PASS'::character varying)::text, ('FAIL'::character varying)::text])))
);


ALTER TABLE public.feasibility_report OWNER TO postgres;

--
-- Name: feasibility_report_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.feasibility_report_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.feasibility_report_seq OWNER TO postgres;

--
-- Name: flyway_schema_history; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.flyway_schema_history (
    installed_rank integer NOT NULL,
    version character varying(50),
    description character varying(200) NOT NULL,
    type character varying(20) NOT NULL,
    script character varying(1000) NOT NULL,
    checksum integer,
    installed_by character varying(100) NOT NULL,
    installed_on timestamp without time zone DEFAULT now() NOT NULL,
    execution_time integer NOT NULL,
    success boolean NOT NULL
);


ALTER TABLE public.flyway_schema_history OWNER TO postgres;

--
-- Name: force_graph_attributes; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.force_graph_attributes (
    id bigint NOT NULL,
    center_strength real,
    collide_strength real,
    force_radial_strength real,
    force_radial_x real,
    force_radial_y real,
    force_x_strength real,
    force_y_strength real,
    link_distance real,
    link_strength real,
    many_body_max_distance real,
    many_body_min_distance real,
    many_body_strength real,
    many_body_theta real
);


ALTER TABLE public.force_graph_attributes OWNER TO postgres;

--
-- Name: force_graph_attributes_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.force_graph_attributes_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.force_graph_attributes_seq OWNER TO postgres;

--
-- Name: interaction_based_validation; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.interaction_based_validation (
    id bigint NOT NULL
);


ALTER TABLE public.interaction_based_validation OWNER TO postgres;

--
-- Name: interaction_based_validation_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.interaction_based_validation_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.interaction_based_validation_seq OWNER TO postgres;

--
-- Name: knowledge_domain; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.knowledge_domain (
    id bigint NOT NULL,
    name character varying(255),
    service_category_id bigint
);


ALTER TABLE public.knowledge_domain OWNER TO postgres;

--
-- Name: knowledge_domain_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.knowledge_domain_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.knowledge_domain_seq OWNER TO postgres;

--
-- Name: knowledge_level; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.knowledge_level (
    id bigint NOT NULL,
    level_ordinal integer NOT NULL,
    name character varying(255),
    service_category_id bigint
);


ALTER TABLE public.knowledge_level OWNER TO postgres;

--
-- Name: knowledge_level_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.knowledge_level_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.knowledge_level_seq OWNER TO postgres;

--
-- Name: node_assignment_feasibility; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.node_assignment_feasibility (
    id bigint NOT NULL,
    cycle_subspan_requirement integer NOT NULL,
    feasibility_report_id bigint NOT NULL,
    work_schema_node_assignment_id bigint NOT NULL
);


ALTER TABLE public.node_assignment_feasibility OWNER TO postgres;

--
-- Name: node_assignment_feasibility_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.node_assignment_feasibility_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.node_assignment_feasibility_seq OWNER TO postgres;

--
-- Name: node_cycle_feasibility; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.node_cycle_feasibility (
    id bigint NOT NULL,
    cycle_subspan_requirement integer NOT NULL,
    feasibility_report_id bigint NOT NULL,
    parent_id bigint,
    work_schema_node_id bigint NOT NULL
);


ALTER TABLE public.node_cycle_feasibility OWNER TO postgres;

--
-- Name: node_cycle_feasibility_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.node_cycle_feasibility_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.node_cycle_feasibility_seq OWNER TO postgres;

--
-- Name: organization; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.organization (
    name character varying(255),
    id bigint NOT NULL,
    type_id bigint
);


ALTER TABLE public.organization OWNER TO postgres;

--
-- Name: organization_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.organization_aud (
    id bigint NOT NULL,
    rev integer NOT NULL,
    name character varying(255)
);


ALTER TABLE public.organization_aud OWNER TO postgres;

--
-- Name: organization_relationship; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.organization_relationship (
    id bigint NOT NULL,
    depth integer NOT NULL,
    weighting real NOT NULL,
    child_id bigint NOT NULL,
    parent_id bigint NOT NULL
);


ALTER TABLE public.organization_relationship OWNER TO postgres;

--
-- Name: organization_relationship_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.organization_relationship_aud (
    id bigint NOT NULL,
    rev integer NOT NULL,
    revtype smallint,
    depth integer,
    weighting real,
    child_id bigint,
    parent_id bigint
);


ALTER TABLE public.organization_relationship_aud OWNER TO postgres;

--
-- Name: organization_relationship_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.organization_relationship_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.organization_relationship_seq OWNER TO postgres;

--
-- Name: organization_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.organization_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.organization_seq OWNER TO postgres;

--
-- Name: organization_type; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.organization_type (
    id bigint NOT NULL,
    name character varying(255)
);


ALTER TABLE public.organization_type OWNER TO postgres;

--
-- Name: organization_type_closure; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.organization_type_closure (
    id bigint NOT NULL,
    depth integer NOT NULL,
    weighting real NOT NULL,
    child_id bigint NOT NULL,
    parent_id bigint NOT NULL
);


ALTER TABLE public.organization_type_closure OWNER TO postgres;

--
-- Name: organization_type_closure_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.organization_type_closure_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.organization_type_closure_seq OWNER TO postgres;

--
-- Name: organization_type_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.organization_type_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.organization_type_seq OWNER TO postgres;

--
-- Name: outcome_based_validation; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.outcome_based_validation (
    success boolean,
    id bigint NOT NULL
);


ALTER TABLE public.outcome_based_validation OWNER TO postgres;

--
-- Name: outcome_based_validation_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.outcome_based_validation_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.outcome_based_validation_seq OWNER TO postgres;

--
-- Name: party; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.party (
    id bigint NOT NULL,
    date_of_birth date
);


ALTER TABLE public.party OWNER TO postgres;

--
-- Name: party_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.party_aud (
    id bigint NOT NULL,
    rev integer NOT NULL,
    revtype smallint,
    dateofbirth date,
    date_of_birth date
);


ALTER TABLE public.party_aud OWNER TO postgres;

--
-- Name: party_graph; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.party_graph (
    id bigint NOT NULL,
    graph_name character varying(255),
    representative_node_id bigint NOT NULL
);


ALTER TABLE public.party_graph OWNER TO postgres;

--
-- Name: party_graph_node; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.party_graph_node (
    id bigint NOT NULL,
    party_id bigint NOT NULL
);


ALTER TABLE public.party_graph_node OWNER TO postgres;

--
-- Name: party_graph_node_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.party_graph_node_aud (
    id bigint NOT NULL,
    rev integer NOT NULL,
    revtype smallint,
    party_id bigint
);


ALTER TABLE public.party_graph_node_aud OWNER TO postgres;

--
-- Name: party_graph_node_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.party_graph_node_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.party_graph_node_seq OWNER TO postgres;

--
-- Name: party_graph_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.party_graph_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.party_graph_seq OWNER TO postgres;

--
-- Name: party_relationship; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.party_relationship (
    id bigint NOT NULL,
    depth integer NOT NULL,
    name character varying(255),
    weighting real NOT NULL,
    child_id bigint,
    parent_id bigint,
    party_relationship_type bigint
);


ALTER TABLE public.party_relationship OWNER TO postgres;

--
-- Name: party_relationship_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.party_relationship_aud (
    id bigint NOT NULL,
    rev integer NOT NULL,
    revtype smallint,
    depth integer,
    name character varying(255),
    weighting real,
    child_id bigint,
    parent_id bigint
);


ALTER TABLE public.party_relationship_aud OWNER TO postgres;

--
-- Name: party_relationship_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.party_relationship_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.party_relationship_seq OWNER TO postgres;

--
-- Name: party_relationship_type; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.party_relationship_type (
    id bigint NOT NULL,
    hierarchical boolean NOT NULL,
    name character varying(255) NOT NULL,
    parent_type_id bigint
);


ALTER TABLE public.party_relationship_type OWNER TO postgres;

--
-- Name: party_relationship_type_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.party_relationship_type_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.party_relationship_type_seq OWNER TO postgres;

--
-- Name: party_role_relationship; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.party_role_relationship (
    party_role_relationship_id bigint NOT NULL,
    name character varying(255),
    from_party_role bigint,
    to_party_role bigint,
    service_product_type bigint,
    from_date timestamp without time zone,
    thru_date timestamp without time zone
);


ALTER TABLE public.party_role_relationship OWNER TO postgres;

--
-- Name: party_role_relationship_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.party_role_relationship_aud (
    party_role_relationship_id bigint NOT NULL,
    rev integer NOT NULL,
    revtype smallint,
    fromdate timestamp(6) without time zone,
    name character varying(255),
    thrudate timestamp(6) without time zone,
    from_party_role bigint,
    to_party_role bigint,
    service_product_type bigint,
    from_date timestamp without time zone,
    thru_date timestamp without time zone
);


ALTER TABLE public.party_role_relationship_aud OWNER TO postgres;

--
-- Name: party_role_relationship_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.party_role_relationship_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.party_role_relationship_seq OWNER TO postgres;

--
-- Name: party_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.party_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.party_seq OWNER TO postgres;

--
-- Name: provider_role_type; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.provider_role_type (
    id bigint NOT NULL,
    name character varying(255) NOT NULL
);


ALTER TABLE public.provider_role_type OWNER TO postgres;

--
-- Name: provider_role_type_work_task_type_suitability; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.provider_role_type_work_task_type_suitability (
    id bigint NOT NULL,
    rating real NOT NULL,
    party_id bigint NOT NULL,
    provider_role_type_id bigint NOT NULL,
    work_task_type_id bigint NOT NULL
);


ALTER TABLE public.provider_role_type_work_task_type_suitability OWNER TO postgres;

--
-- Name: work_task_type_to_provider_role_type_suitability_view; Type: VIEW; Schema: public; Owner: postgres
--

CREATE VIEW public.work_task_type_to_provider_role_type_suitability_view AS
 SELECT wtt_rv.work_task_type_id,
    rt_wtt_s.party_id,
    rt_wtt_s.rating,
    rt_wtt_s.provider_role_type_id
   FROM (((public.work_task_to_resource_view wtt_rv
     JOIN public.provider_role_type rt ON ((wtt_rv.provider_role_type_id = rt.id)))
     JOIN public.provider_role_type_work_task_type_suitability rt_wtt_s ON (((rt.id = rt_wtt_s.provider_role_type_id) AND (wtt_rv.work_task_type_id = rt_wtt_s.work_task_type_id))))
     JOIN public.party r ON ((r.id = rt_wtt_s.party_id)))
  WHERE (rt_wtt_s.rating > (0)::double precision);


ALTER VIEW public.work_task_type_to_provider_role_type_suitability_view OWNER TO postgres;

--
-- Name: party_to_work_task_type_classification; Type: VIEW; Schema: public; Owner: postgres
--

CREATE VIEW public.party_to_work_task_type_classification AS
 SELECT party_id AS id,
    string_agg((work_task_type_id)::text, ','::text ORDER BY work_task_type_id) AS work_task_type_subset,
    dense_rank() OVER (ORDER BY (string_agg((work_task_type_id)::text, ','::text ORDER BY work_task_type_id))) AS party_to_work_task_type_class
   FROM public.work_task_type_to_provider_role_type_suitability_view
  GROUP BY party_id;


ALTER VIEW public.party_to_work_task_type_classification OWNER TO postgres;

--
-- Name: person; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.person (
    person_name_splitting_strategy character varying(255) NOT NULL,
    id bigint NOT NULL,
    CONSTRAINT person_person_name_splitting_strategy_check CHECK (((person_name_splitting_strategy)::text = ANY (ARRAY[('FAMILY_NAME_FIRST_PERSONAL_NAME_SECOND'::character varying)::text, ('PERSONAL_NAME_FIRST_FAMILY_NAME_LAST'::character varying)::text])))
);


ALTER TABLE public.person OWNER TO postgres;

--
-- Name: person_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.person_aud (
    id bigint NOT NULL,
    rev integer NOT NULL,
    person_name_splitting_strategy character varying(255),
    CONSTRAINT person_aud_person_name_splitting_strategy_check CHECK (((person_name_splitting_strategy)::text = ANY (ARRAY[('FAMILY_NAME_FIRST_PERSONAL_NAME_SECOND'::character varying)::text, ('PERSONAL_NAME_FIRST_FAMILY_NAME_LAST'::character varying)::text])))
);


ALTER TABLE public.person_aud OWNER TO postgres;

--
-- Name: person_name; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.person_name (
    id bigint NOT NULL,
    value character varying(255)
);


ALTER TABLE public.person_name OWNER TO postgres;

--
-- Name: person_name_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.person_name_aud (
    id bigint NOT NULL,
    rev integer NOT NULL,
    revtype smallint,
    value character varying(255)
);


ALTER TABLE public.person_name_aud OWNER TO postgres;

--
-- Name: person_name_join; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.person_name_join (
    id bigint NOT NULL,
    name_ordinal smallint NOT NULL,
    person_id bigint NOT NULL,
    person_name_id bigint NOT NULL
);


ALTER TABLE public.person_name_join OWNER TO postgres;

--
-- Name: person_name_join_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.person_name_join_aud (
    id bigint NOT NULL,
    rev integer NOT NULL,
    revtype smallint,
    name_ordinal smallint,
    person_id bigint,
    person_name_id bigint
);


ALTER TABLE public.person_name_join_aud OWNER TO postgres;

--
-- Name: person_name_join_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.person_name_join_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.person_name_join_seq OWNER TO postgres;

--
-- Name: person_name_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.person_name_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.person_name_seq OWNER TO postgres;

--
-- Name: person_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.person_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.person_seq OWNER TO postgres;

--
-- Name: provider_role; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.provider_role (
    maximum_weekly_hours real NOT NULL,
    id bigint NOT NULL,
    knowledge_domain_id bigint,
    party_id bigint NOT NULL,
    type_id bigint
);


ALTER TABLE public.provider_role OWNER TO postgres;

--
-- Name: provider_role_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.provider_role_aud (
    id bigint NOT NULL,
    rev integer NOT NULL,
    maximum_weekly_hours real,
    knowledge_domain_id bigint,
    party_id bigint,
    type_id bigint
);


ALTER TABLE public.provider_role_aud OWNER TO postgres;

--
-- Name: provider_role_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.provider_role_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.provider_role_seq OWNER TO postgres;

--
-- Name: provider_role_type_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.provider_role_type_aud (
    id bigint NOT NULL,
    rev integer NOT NULL,
    revtype smallint,
    name character varying(255)
);


ALTER TABLE public.provider_role_type_aud OWNER TO postgres;

--
-- Name: provider_role_type_classification_item; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.provider_role_type_classification_item (
    id bigint NOT NULL,
    party_id bigint NOT NULL,
    task_type_classification_id bigint NOT NULL
);


ALTER TABLE public.provider_role_type_classification_item OWNER TO postgres;

--
-- Name: provider_role_type_classification_item_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.provider_role_type_classification_item_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.provider_role_type_classification_item_seq OWNER TO postgres;

--
-- Name: provider_role_type_closure; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.provider_role_type_closure (
    id bigint NOT NULL,
    depth integer NOT NULL,
    weighting real NOT NULL,
    child_id bigint NOT NULL,
    parent_id bigint NOT NULL
);


ALTER TABLE public.provider_role_type_closure OWNER TO postgres;

--
-- Name: provider_role_type_closure_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.provider_role_type_closure_aud (
    id bigint NOT NULL,
    rev integer NOT NULL,
    revtype smallint,
    depth integer,
    weighting real,
    child_id bigint,
    parent_id bigint
);


ALTER TABLE public.provider_role_type_closure_aud OWNER TO postgres;

--
-- Name: provider_role_type_closure_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.provider_role_type_closure_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.provider_role_type_closure_seq OWNER TO postgres;

--
-- Name: provider_role_type_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.provider_role_type_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.provider_role_type_seq OWNER TO postgres;

--
-- Name: provider_role_type_work_task_type_suitability_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.provider_role_type_work_task_type_suitability_aud (
    id bigint NOT NULL,
    rev integer NOT NULL,
    revtype smallint,
    rating real,
    party_id bigint,
    provider_role_type_id bigint,
    work_task_type_id bigint
);


ALTER TABLE public.provider_role_type_work_task_type_suitability_aud OWNER TO postgres;

--
-- Name: queue_tree_node; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.queue_tree_node (
    id uuid NOT NULL,
    degree_of_nesting integer NOT NULL,
    failure_count integer,
    node_number integer NOT NULL,
    success_count integer,
    task_size integer NOT NULL,
    build_metric_id uuid NOT NULL
);


ALTER TABLE public.queue_tree_node OWNER TO postgres;

--
-- Name: resource_requirement_item_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.resource_requirement_item_aud (
    id bigint NOT NULL,
    rev integer NOT NULL,
    revtype smallint,
    number_required integer,
    asset_role_type_id bigint,
    provider_role_type_id bigint,
    work_task_type_resource_requirement_id bigint
);


ALTER TABLE public.resource_requirement_item_aud OWNER TO postgres;

--
-- Name: resource_requirement_item_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.resource_requirement_item_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.resource_requirement_item_seq OWNER TO postgres;

--
-- Name: revinfo; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.revinfo (
    rev integer NOT NULL,
    revtstmp bigint
);


ALTER TABLE public.revinfo OWNER TO postgres;

--
-- Name: revinfo_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.revinfo_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.revinfo_seq OWNER TO postgres;

--
-- Name: role; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.role (
    id bigint NOT NULL,
    color_code character varying(6),
    name character varying(255),
    start_date timestamp without time zone,
    thru_date timestamp without time zone
);


ALTER TABLE public.role OWNER TO postgres;

--
-- Name: role_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.role_aud (
    id bigint NOT NULL,
    rev integer NOT NULL,
    revtype smallint,
    color_code character varying(6),
    name character varying(255),
    startdate timestamp(6) without time zone,
    thrudate timestamp(6) without time zone,
    start_date timestamp without time zone,
    thru_date timestamp without time zone
);


ALTER TABLE public.role_aud OWNER TO postgres;

--
-- Name: role_availability; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.role_availability (
    id bigint NOT NULL,
    cycle_subspan_id bigint NOT NULL,
    party_id bigint NOT NULL,
    provider_party_role_id bigint NOT NULL,
    availability_code smallint
);


ALTER TABLE public.role_availability OWNER TO postgres;

--
-- Name: role_availability_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.role_availability_aud (
    id bigint NOT NULL,
    rev integer NOT NULL,
    revtype smallint,
    availabilitycode smallint,
    cycle_subspan_id bigint,
    party_id bigint,
    provider_party_role_id bigint,
    availability_code smallint,
    CONSTRAINT role_availability_aud_availabilitycode_check CHECK (((availabilitycode >= 0) AND (availabilitycode <= 3)))
);


ALTER TABLE public.role_availability_aud OWNER TO postgres;

--
-- Name: role_availability_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.role_availability_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.role_availability_seq OWNER TO postgres;

--
-- Name: role_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.role_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.role_seq OWNER TO postgres;

--
-- Name: schedule; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.schedule (
    id bigint NOT NULL,
    active boolean NOT NULL,
    creation_date_time timestamp(6) without time zone NOT NULL,
    from_date timestamp(6) without time zone,
    status character varying(255) NOT NULL,
    thru_date timestamp(6) without time zone,
    cycle_id bigint NOT NULL,
    CONSTRAINT schedule_status_check CHECK (((status)::text = ANY (ARRAY[('PENDING'::character varying)::text, ('PASS'::character varying)::text, ('FAIL'::character varying)::text])))
);


ALTER TABLE public.schedule OWNER TO postgres;

--
-- Name: schedule_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.schedule_aud (
    id bigint NOT NULL,
    rev integer NOT NULL,
    revtype smallint,
    active boolean,
    creation_date_time timestamp(6) without time zone,
    from_date timestamp(6) without time zone,
    status character varying(255),
    thru_date timestamp(6) without time zone,
    cycle_id bigint,
    CONSTRAINT schedule_aud_status_check CHECK (((status)::text = ANY (ARRAY[('PENDING'::character varying)::text, ('PASS'::character varying)::text, ('FAIL'::character varying)::text])))
);


ALTER TABLE public.schedule_aud OWNER TO postgres;

--
-- Name: schedule_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.schedule_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.schedule_seq OWNER TO postgres;

--
-- Name: service_category; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.service_category (
    id bigint NOT NULL,
    name character varying(255),
    knowledge_domain_descriptor character varying(255),
    knowledge_level_descriptor character varying(255)
);


ALTER TABLE public.service_category OWNER TO postgres;

--
-- Name: service_category_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.service_category_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.service_category_seq OWNER TO postgres;

--
-- Name: static_delivery_allocation; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.static_delivery_allocation (
    id bigint NOT NULL,
    cycle_id bigint NOT NULL,
    delivery_allocation_id bigint NOT NULL
);


ALTER TABLE public.static_delivery_allocation OWNER TO postgres;

--
-- Name: static_delivery_allocation_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.static_delivery_allocation_aud (
    id bigint NOT NULL,
    rev integer NOT NULL,
    revtype smallint,
    cycle_id bigint,
    delivery_allocation_id bigint
);


ALTER TABLE public.static_delivery_allocation_aud OWNER TO postgres;

--
-- Name: static_delivery_allocation_item; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.static_delivery_allocation_item (
    id bigint NOT NULL,
    cycle_subspan_group_id uuid NOT NULL,
    static_delivery_allocation_id bigint NOT NULL
);


ALTER TABLE public.static_delivery_allocation_item OWNER TO postgres;

--
-- Name: static_delivery_allocation_item_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.static_delivery_allocation_item_aud (
    id bigint NOT NULL,
    rev integer NOT NULL,
    revtype smallint,
    cycle_subspan_group_id uuid,
    static_delivery_allocation_id bigint
);


ALTER TABLE public.static_delivery_allocation_item_aud OWNER TO postgres;

--
-- Name: static_delivery_allocation_item_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.static_delivery_allocation_item_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.static_delivery_allocation_item_seq OWNER TO postgres;

--
-- Name: static_delivery_allocation_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.static_delivery_allocation_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.static_delivery_allocation_seq OWNER TO postgres;

--
-- Name: task_sequence_schema; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.task_sequence_schema (
    id bigint NOT NULL,
    description character varying(255),
    name character varying(36)
);


ALTER TABLE public.task_sequence_schema OWNER TO postgres;

--
-- Name: task_sequence_schema_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.task_sequence_schema_aud (
    id bigint NOT NULL,
    rev integer NOT NULL,
    revtype smallint,
    description character varying(255),
    name character varying(36)
);


ALTER TABLE public.task_sequence_schema_aud OWNER TO postgres;

--
-- Name: task_sequence_schema_item; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.task_sequence_schema_item (
    id bigint NOT NULL,
    sequence_position integer NOT NULL,
    task_sequence_schema_id bigint NOT NULL,
    work_task_type_id bigint
);


ALTER TABLE public.task_sequence_schema_item OWNER TO postgres;

--
-- Name: task_sequence_schema_item_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.task_sequence_schema_item_aud (
    id bigint NOT NULL,
    rev integer NOT NULL,
    revtype smallint,
    sequence_position integer,
    task_sequence_schema_id bigint,
    work_task_type_id bigint
);


ALTER TABLE public.task_sequence_schema_item_aud OWNER TO postgres;

--
-- Name: task_sequence_schema_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.task_sequence_schema_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.task_sequence_schema_seq OWNER TO postgres;

--
-- Name: task_type_classification; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.task_type_classification (
    id bigint NOT NULL,
    classification_type character varying(255) NOT NULL,
    cycle_subspan_total integer,
    name character varying(50),
    feasibility_report_id bigint NOT NULL,
    CONSTRAINT task_type_classification_classification_type_check CHECK (((classification_type)::text = ANY (ARRAY[('WORK_TASK_TYPE_TO_ASSET'::character varying)::text, ('WORK_TASK_TYPE_TO_PARTY'::character varying)::text, ('PARTY_TO_WORK_TASK_TYPE'::character varying)::text, ('ASSET_TO_WORK_TASK_TYPE'::character varying)::text])))
);


ALTER TABLE public.task_type_classification OWNER TO postgres;

--
-- Name: task_type_classification_feasibility; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.task_type_classification_feasibility (
    id bigint NOT NULL,
    feasibility_report_id bigint NOT NULL,
    root_task_type_classification_id bigint NOT NULL
);


ALTER TABLE public.task_type_classification_feasibility OWNER TO postgres;

--
-- Name: task_type_classification_feasibility_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.task_type_classification_feasibility_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.task_type_classification_feasibility_seq OWNER TO postgres;

--
-- Name: task_type_classification_item; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.task_type_classification_item (
    id bigint NOT NULL,
    task_type_classification_id bigint NOT NULL,
    work_task_type_id bigint NOT NULL
);


ALTER TABLE public.task_type_classification_item OWNER TO postgres;

--
-- Name: task_type_classification_item_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.task_type_classification_item_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.task_type_classification_item_seq OWNER TO postgres;

--
-- Name: task_type_classification_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.task_type_classification_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.task_type_classification_seq OWNER TO postgres;

--
-- Name: time_division; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.time_division (
    id bigint NOT NULL,
    instant time(6) without time zone
);


ALTER TABLE public.time_division OWNER TO postgres;

--
-- Name: time_division_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.time_division_aud (
    id bigint NOT NULL,
    rev integer NOT NULL,
    revtype smallint,
    instant time(6) without time zone
);


ALTER TABLE public.time_division_aud OWNER TO postgres;

--
-- Name: time_division_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.time_division_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.time_division_id_seq OWNER TO postgres;

--
-- Name: time_division_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.time_division_id_seq OWNED BY public.time_division.id;


--
-- Name: time_span; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.time_span (
    id bigint NOT NULL,
    name character varying(255),
    end_time_division_id bigint,
    start_time_division_id bigint
);


ALTER TABLE public.time_span OWNER TO postgres;

--
-- Name: time_span_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.time_span_aud (
    id bigint NOT NULL,
    rev integer NOT NULL,
    revtype smallint,
    name character varying(255),
    end_time_division_id bigint,
    start_time_division_id bigint
);


ALTER TABLE public.time_span_aud OWNER TO postgres;

--
-- Name: time_span_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.time_span_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.time_span_seq OWNER TO postgres;

--
-- Name: user_role; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.user_role (
    id bigint NOT NULL,
    party_id bigint,
    service_category_id bigint NOT NULL,
    user_role_type_id bigint
);


ALTER TABLE public.user_role OWNER TO postgres;

--
-- Name: user_role_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.user_role_aud (
    id bigint NOT NULL,
    rev integer NOT NULL,
    party_id bigint,
    service_category_id bigint,
    user_role_type_id bigint
);


ALTER TABLE public.user_role_aud OWNER TO postgres;

--
-- Name: user_role_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.user_role_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.user_role_seq OWNER TO postgres;

--
-- Name: user_role_type; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.user_role_type (
    id bigint NOT NULL,
    name character varying(255) NOT NULL
);


ALTER TABLE public.user_role_type OWNER TO postgres;

--
-- Name: user_role_type_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.user_role_type_aud (
    id bigint NOT NULL,
    rev integer NOT NULL,
    revtype smallint,
    name character varying(255)
);


ALTER TABLE public.user_role_type_aud OWNER TO postgres;

--
-- Name: user_role_type_closure; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.user_role_type_closure (
    id bigint NOT NULL,
    depth integer NOT NULL,
    weighting real NOT NULL,
    child_id bigint NOT NULL,
    parent_id bigint NOT NULL
);


ALTER TABLE public.user_role_type_closure OWNER TO postgres;

--
-- Name: user_role_type_closure_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.user_role_type_closure_aud (
    id bigint NOT NULL,
    rev integer NOT NULL,
    revtype smallint,
    depth integer,
    weighting real,
    child_id bigint,
    parent_id bigint
);


ALTER TABLE public.user_role_type_closure_aud OWNER TO postgres;

--
-- Name: user_role_type_closure_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.user_role_type_closure_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.user_role_type_closure_seq OWNER TO postgres;

--
-- Name: user_role_type_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.user_role_type_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.user_role_type_seq OWNER TO postgres;

--
-- Name: work_project; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.work_project (
    id bigint NOT NULL,
    name character varying(255),
    notes oid
);


ALTER TABLE public.work_project OWNER TO postgres;

--
-- Name: work_project_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.work_project_aud (
    id bigint NOT NULL,
    rev integer NOT NULL,
    revtype smallint,
    name character varying(255),
    notes character varying
);


ALTER TABLE public.work_project_aud OWNER TO postgres;

--
-- Name: work_project_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.work_project_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.work_project_seq OWNER TO postgres;

--
-- Name: work_project_series; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.work_project_series (
    id uuid NOT NULL,
    schedule_id bigint NOT NULL,
    work_project_series_assignment_id bigint,
    work_project_series_schema uuid NOT NULL,
    completed_status boolean NOT NULL
);


ALTER TABLE public.work_project_series OWNER TO postgres;

--
-- Name: work_project_series_assignment; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.work_project_series_assignment (
    id bigint NOT NULL,
    organization_id bigint NOT NULL,
    source_node_id bigint NOT NULL,
    work_project_series_id uuid NOT NULL
);


ALTER TABLE public.work_project_series_assignment OWNER TO postgres;

--
-- Name: work_project_series_assignment_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.work_project_series_assignment_aud (
    id bigint NOT NULL,
    rev integer NOT NULL,
    revtype smallint,
    organization_id bigint,
    source_node_id bigint,
    work_project_series_id uuid
);


ALTER TABLE public.work_project_series_assignment_aud OWNER TO postgres;

--
-- Name: work_project_series_assignment_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.work_project_series_assignment_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.work_project_series_assignment_seq OWNER TO postgres;

--
-- Name: work_project_series_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.work_project_series_aud (
    id uuid NOT NULL,
    rev integer NOT NULL,
    revtype smallint,
    completedstatus boolean,
    schedule_id bigint,
    work_project_series_assignment_id bigint,
    work_project_series_schema uuid,
    completed_status boolean
);


ALTER TABLE public.work_project_series_aud OWNER TO postgres;

--
-- Name: work_project_series_enrollment; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.work_project_series_enrollment (
    id bigint NOT NULL,
    from_date date,
    thru_date date,
    user_party_role_id bigint NOT NULL,
    work_project_series_id uuid
);


ALTER TABLE public.work_project_series_enrollment OWNER TO postgres;

--
-- Name: work_project_series_enrollment_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.work_project_series_enrollment_aud (
    id bigint NOT NULL,
    rev integer NOT NULL,
    revtype smallint,
    from_date date,
    thru_date date,
    user_party_role_id bigint,
    work_project_series_id uuid
);


ALTER TABLE public.work_project_series_enrollment_aud OWNER TO postgres;

--
-- Name: work_project_series_enrollment_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.work_project_series_enrollment_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.work_project_series_enrollment_seq OWNER TO postgres;

--
-- Name: work_project_series_metric; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.work_project_series_metric (
    id bigint NOT NULL,
    finite_cost_count integer NOT NULL,
    infinity_cost_count integer,
    build_metric_id uuid NOT NULL,
    cycle_subspan_group_id uuid NOT NULL,
    work_project_series_id uuid NOT NULL
);


ALTER TABLE public.work_project_series_metric OWNER TO postgres;

--
-- Name: work_project_series_metric_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.work_project_series_metric_aud (
    id bigint NOT NULL,
    rev integer NOT NULL,
    revtype smallint,
    finite_cost_count integer,
    infinity_cost_count integer,
    cycle_subspan_group_id uuid,
    work_project_series_id uuid
);


ALTER TABLE public.work_project_series_metric_aud OWNER TO postgres;

--
-- Name: work_project_series_metric_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.work_project_series_metric_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.work_project_series_metric_seq OWNER TO postgres;

--
-- Name: work_project_series_node_link; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.work_project_series_node_link (
    id bigint NOT NULL,
    work_project_series_to_string character varying(255),
    outcome_id uuid,
    queue_tree_node_id uuid,
    work_project_series_id uuid NOT NULL
);


ALTER TABLE public.work_project_series_node_link OWNER TO postgres;

--
-- Name: work_project_series_node_link_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.work_project_series_node_link_aud (
    id bigint NOT NULL,
    rev integer NOT NULL,
    revtype smallint,
    work_project_series_to_string character varying(255),
    outcome_id uuid,
    work_project_series_id uuid
);


ALTER TABLE public.work_project_series_node_link_aud OWNER TO postgres;

--
-- Name: work_project_series_node_link_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.work_project_series_node_link_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.work_project_series_node_link_seq OWNER TO postgres;

--
-- Name: work_project_series_schema; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.work_project_series_schema (
    id uuid NOT NULL,
    name character varying(255),
    user_to_provider_ratio real,
    work_project_bandwidth integer,
    work_task_type_id bigint NOT NULL
);


ALTER TABLE public.work_project_series_schema OWNER TO postgres;

--
-- Name: work_project_series_schema_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.work_project_series_schema_aud (
    id uuid NOT NULL,
    rev integer NOT NULL,
    revtype smallint,
    name character varying(255),
    user_to_provider_ratio real,
    work_project_bandwidth integer,
    work_task_type_id bigint
);


ALTER TABLE public.work_project_series_schema_aud OWNER TO postgres;

--
-- Name: work_schema_closure; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.work_schema_closure (
    id bigint NOT NULL,
    depth integer NOT NULL,
    weighting real NOT NULL,
    child_id bigint NOT NULL,
    parent_id bigint NOT NULL
);


ALTER TABLE public.work_schema_closure OWNER TO postgres;

--
-- Name: work_schema_closure_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.work_schema_closure_aud (
    id bigint NOT NULL,
    rev integer NOT NULL,
    revtype smallint,
    depth integer,
    weighting real,
    child_id bigint,
    parent_id bigint
);


ALTER TABLE public.work_schema_closure_aud OWNER TO postgres;

--
-- Name: work_schema_closure_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.work_schema_closure_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.work_schema_closure_seq OWNER TO postgres;

--
-- Name: work_schema_node; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.work_schema_node (
    id bigint NOT NULL,
    allow_bundle boolean NOT NULL,
    dominance_factor real NOT NULL,
    name character varying(50),
    prefer_carousel boolean NOT NULL,
    priority real NOT NULL,
    carousel_id uuid,
    carousel_group_id uuid,
    carousel_option_id bigint,
    knowledge_domain_id bigint,
    knowledge_level_id bigint,
    work_project_series_schema_id uuid,
    CONSTRAINT work_schema_node_check CHECK ((((((work_project_series_schema_id IS NOT NULL))::integer + ((carousel_group_id IS NOT NULL))::integer) + ((carousel_id IS NOT NULL))::integer) <= 1)),
    CONSTRAINT work_schema_node_check1 CHECK ((((carousel_option_id IS NOT NULL))::integer <= ((work_project_series_schema_id IS NOT NULL))::integer))
);


ALTER TABLE public.work_schema_node OWNER TO postgres;

--
-- Name: work_schema_node_assignment; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.work_schema_node_assignment (
    id bigint NOT NULL,
    organization_id bigint NOT NULL,
    work_schema_node_id bigint
);


ALTER TABLE public.work_schema_node_assignment OWNER TO postgres;

--
-- Name: work_schema_node_assignment_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.work_schema_node_assignment_aud (
    id bigint NOT NULL,
    rev integer NOT NULL,
    revtype smallint,
    organization_id bigint,
    work_schema_node_id bigint
);


ALTER TABLE public.work_schema_node_assignment_aud OWNER TO postgres;

--
-- Name: work_schema_node_assignment_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.work_schema_node_assignment_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.work_schema_node_assignment_seq OWNER TO postgres;

--
-- Name: work_schema_node_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.work_schema_node_aud (
    id bigint NOT NULL,
    rev integer NOT NULL,
    revtype smallint,
    allow_bundle boolean,
    dominance_factor real,
    name character varying(50),
    prefer_carousel boolean,
    priority real,
    carousel_id uuid,
    carousel_group_id uuid,
    carousel_option_id bigint,
    work_project_series_schema_id uuid
);


ALTER TABLE public.work_schema_node_aud OWNER TO postgres;

--
-- Name: work_schema_node_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.work_schema_node_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.work_schema_node_seq OWNER TO postgres;

--
-- Name: work_task; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.work_task (
    completed_date timestamp(6) without time zone,
    created_date timestamp(6) without time zone NOT NULL,
    due_date timestamp(6) without time zone NOT NULL,
    notes oid,
    id bigint NOT NULL,
    commissioning_user_id bigint NOT NULL,
    type_id bigint,
    work_project_id bigint
);


ALTER TABLE public.work_task OWNER TO postgres;

--
-- Name: work_task_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.work_task_aud (
    id bigint NOT NULL,
    rev integer NOT NULL,
    completed_date timestamp(6) without time zone,
    created_date timestamp(6) without time zone,
    due_date timestamp(6) without time zone,
    notes character varying,
    commissioning_user_id bigint,
    type_id bigint,
    work_project_id bigint
);


ALTER TABLE public.work_task_aud OWNER TO postgres;

--
-- Name: work_task_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.work_task_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.work_task_seq OWNER TO postgres;

--
-- Name: work_task_series; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.work_task_series (
    id bigint NOT NULL,
    cycle_subspan_group_id uuid,
    provider_party_role_id bigint,
    work_project_series_id uuid,
    work_task_type_id bigint
);


ALTER TABLE public.work_task_series OWNER TO postgres;

--
-- Name: work_task_series_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.work_task_series_aud (
    id bigint NOT NULL,
    rev integer NOT NULL,
    revtype smallint,
    cycle_subspan_group_id uuid,
    provider_party_role_id bigint,
    work_project_series_id uuid,
    work_task_type_id bigint
);


ALTER TABLE public.work_task_series_aud OWNER TO postgres;

--
-- Name: work_task_series_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.work_task_series_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.work_task_series_seq OWNER TO postgres;

--
-- Name: work_task_series_unit; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.work_task_series_unit (
    id bigint NOT NULL,
    cycle_subspan_id bigint NOT NULL,
    party_id bigint NOT NULL,
    schedule_id bigint,
    work_task_series_id bigint NOT NULL
);


ALTER TABLE public.work_task_series_unit OWNER TO postgres;

--
-- Name: work_task_series_unit_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.work_task_series_unit_aud (
    id bigint NOT NULL,
    rev integer NOT NULL,
    revtype smallint,
    cycle_subspan_id bigint,
    party_id bigint,
    schedule_id bigint,
    work_task_series_id bigint
);


ALTER TABLE public.work_task_series_unit_aud OWNER TO postgres;

--
-- Name: work_task_series_unit_enrollment; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.work_task_series_unit_enrollment (
    id bigint NOT NULL,
    cycle_subspan_id bigint NOT NULL,
    party_id bigint NOT NULL,
    schedule_id bigint NOT NULL,
    user_role_id bigint NOT NULL,
    work_project_series_enrollment_id bigint NOT NULL
);


ALTER TABLE public.work_task_series_unit_enrollment OWNER TO postgres;

--
-- Name: work_task_series_unit_enrollment_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.work_task_series_unit_enrollment_aud (
    id bigint NOT NULL,
    rev integer NOT NULL,
    revtype smallint,
    cycle_subspan_id bigint,
    party_id bigint,
    schedule_id bigint,
    user_role_id bigint,
    work_project_series_enrollment_id bigint
);


ALTER TABLE public.work_task_series_unit_enrollment_aud OWNER TO postgres;

--
-- Name: work_task_series_unit_enrollment_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.work_task_series_unit_enrollment_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.work_task_series_unit_enrollment_seq OWNER TO postgres;

--
-- Name: work_task_series_unit_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.work_task_series_unit_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.work_task_series_unit_seq OWNER TO postgres;

--
-- Name: work_task_type_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.work_task_type_aud (
    id bigint NOT NULL,
    rev integer NOT NULL,
    revtype smallint,
    duration_in_cycle_subspans integer,
    duration_in_minutes integer,
    name character varying(255),
    short_code character varying(2),
    work_task_type_resource_requirement_id bigint
);


ALTER TABLE public.work_task_type_aud OWNER TO postgres;

--
-- Name: work_task_type_closure; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.work_task_type_closure (
    id bigint NOT NULL,
    depth integer NOT NULL,
    weighting real NOT NULL,
    child bigint,
    parent bigint
);


ALTER TABLE public.work_task_type_closure OWNER TO postgres;

--
-- Name: work_task_type_closure_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.work_task_type_closure_aud (
    id bigint NOT NULL,
    rev integer NOT NULL,
    revtype smallint,
    depth integer,
    weighting real,
    child bigint,
    parent bigint
);


ALTER TABLE public.work_task_type_closure_aud OWNER TO postgres;

--
-- Name: work_task_type_closure_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.work_task_type_closure_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.work_task_type_closure_seq OWNER TO postgres;

--
-- Name: work_task_type_cycle_layer_exclusion; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.work_task_type_cycle_layer_exclusion (
    id bigint NOT NULL,
    cycle_layer_id bigint NOT NULL,
    work_task_type_id bigint NOT NULL
);


ALTER TABLE public.work_task_type_cycle_layer_exclusion OWNER TO postgres;

--
-- Name: work_task_type_cycle_layer_exclusion_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.work_task_type_cycle_layer_exclusion_aud (
    id bigint NOT NULL,
    rev integer NOT NULL,
    revtype smallint,
    cycle_layer_id bigint,
    work_task_type_id bigint
);


ALTER TABLE public.work_task_type_cycle_layer_exclusion_aud OWNER TO postgres;

--
-- Name: work_task_type_cycle_layer_exclusion_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.work_task_type_cycle_layer_exclusion_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.work_task_type_cycle_layer_exclusion_seq OWNER TO postgres;

--
-- Name: work_task_type_resource_requirement_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.work_task_type_resource_requirement_aud (
    id bigint NOT NULL,
    rev integer NOT NULL,
    revtype smallint
);


ALTER TABLE public.work_task_type_resource_requirement_aud OWNER TO postgres;

--
-- Name: work_task_type_resource_requirement_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.work_task_type_resource_requirement_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.work_task_type_resource_requirement_seq OWNER TO postgres;

--
-- Name: work_task_type_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.work_task_type_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.work_task_type_seq OWNER TO postgres;

--
-- Name: work_task_type_to_asset_classification; Type: VIEW; Schema: public; Owner: postgres
--

CREATE VIEW public.work_task_type_to_asset_classification AS
 SELECT work_task_type_id AS id,
    string_agg((asset_id)::text, ','::text ORDER BY asset_id) AS asset_subset,
    dense_rank() OVER (ORDER BY (string_agg((asset_id)::text, ','::text ORDER BY asset_id))) AS work_task_type_to_asset_class
   FROM public.work_task_type_to_asset_role_type_suitability_view
  GROUP BY work_task_type_id;


ALTER VIEW public.work_task_type_to_asset_classification OWNER TO postgres;

--
-- Name: work_task_type_to_party_classification; Type: VIEW; Schema: public; Owner: postgres
--

CREATE VIEW public.work_task_type_to_party_classification AS
 SELECT work_task_type_id AS id,
    string_agg((party_id)::text, ','::text ORDER BY party_id) AS party_subset,
    dense_rank() OVER (ORDER BY (string_agg((party_id)::text, ','::text ORDER BY party_id))) AS work_task_type_to_party_class
   FROM public.work_task_type_to_provider_role_type_suitability_view
  GROUP BY work_task_type_id;


ALTER VIEW public.work_task_type_to_party_classification OWNER TO postgres;

--
-- Name: work_task_utilization; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.work_task_utilization (
    id bigint NOT NULL,
    asset_role_id bigint,
    work_task_id bigint NOT NULL
);


ALTER TABLE public.work_task_utilization OWNER TO postgres;

--
-- Name: work_task_utilization_aud; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.work_task_utilization_aud (
    id bigint NOT NULL,
    rev integer NOT NULL,
    revtype smallint,
    asset_role_id bigint,
    work_task_id bigint
);


ALTER TABLE public.work_task_utilization_aud OWNER TO postgres;

--
-- Name: work_task_utilization_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.work_task_utilization_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.work_task_utilization_seq OWNER TO postgres;

--
-- Name: time_division id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.time_division ALTER COLUMN id SET DEFAULT nextval('public.time_division_id_seq'::regclass);


--
-- Data for Name: asset; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: asset_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: asset_classification_item; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: asset_closure; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: asset_closure_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: asset_role; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: asset_role_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: asset_role_type; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: asset_role_type_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: asset_role_type_closure; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: asset_role_type_closure_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: asset_role_work_task_suitability; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: asset_role_work_task_suitability_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: asset_type; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: asset_type_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: asset_type_closure; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: asset_type_closure_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: bandwidth_feasibility_layer; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: bandwidth_feasibility_layer_item; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: build_metric; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: calendar; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: calendar_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: carousel; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: carousel_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: carousel_group; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: carousel_group_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: carousel_group_option; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: carousel_group_option_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: carousel_option; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: carousel_option_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: carousel_order; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: carousel_order_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: carousel_order_item; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: carousel_order_item_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: cycle; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: cycle_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: cycle_layer; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: cycle_layer_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: cycle_layer_item; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: cycle_layer_item_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: cycle_subspan; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: cycle_subspan_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: cycle_subspan_group; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: cycle_subspan_group_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: cycle_subspan_group_snapshot; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: cycle_subspan_join; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: cycle_subspan_join_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: delivery_allocation; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: delivery_allocation_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: delivery_validation_type; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: event; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: event_attendance; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: event_attendance_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: event_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: event_reason; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: event_reason_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: feasibility_report; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: flyway_schema_history; Type: TABLE DATA; Schema: public; Owner: postgres
--

INSERT INTO public.flyway_schema_history (installed_rank, version, description, type, script, checksum, installed_by, installed_on, execution_time, success) VALUES (1, '1', 'Initial Setup', 'SQL', 'V1__Initial_Setup.sql', 1308375310, 'postgres', '2024-08-03 18:34:53.05857', 512, true);
INSERT INTO public.flyway_schema_history (installed_rank, version, description, type, script, checksum, installed_by, installed_on, execution_time, success) VALUES (2, '2', '', 'SQL', 'V2__.sql', 397064908, 'postgres', '2024-08-03 18:36:40.401066', 28, true);


--
-- Data for Name: force_graph_attributes; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: interaction_based_validation; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: knowledge_domain; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: knowledge_level; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: node_assignment_feasibility; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: node_cycle_feasibility; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: organization; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: organization_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: organization_relationship; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: organization_relationship_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: organization_type; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: organization_type_closure; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: outcome_based_validation; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: party; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: party_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: party_graph; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: party_graph_node; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: party_graph_node_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: party_relationship; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: party_relationship_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: party_relationship_type; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: party_role_relationship; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: party_role_relationship_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: person; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: person_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: person_name; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: person_name_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: person_name_join; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: person_name_join_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: provider_role; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: provider_role_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: provider_role_type; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: provider_role_type_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: provider_role_type_classification_item; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: provider_role_type_closure; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: provider_role_type_closure_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: provider_role_type_work_task_type_suitability; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: provider_role_type_work_task_type_suitability_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: queue_tree_node; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: resource_requirement_item; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: resource_requirement_item_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: revinfo; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: role; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: role_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: role_availability; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: role_availability_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: schedule; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: schedule_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: service_category; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: static_delivery_allocation; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: static_delivery_allocation_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: static_delivery_allocation_item; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: static_delivery_allocation_item_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: task_sequence_schema; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: task_sequence_schema_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: task_sequence_schema_item; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: task_sequence_schema_item_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: task_type_classification; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: task_type_classification_feasibility; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: task_type_classification_item; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: time_division; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: time_division_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: time_span; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: time_span_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: user_role; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: user_role_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: user_role_type; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: user_role_type_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: user_role_type_closure; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: user_role_type_closure_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: work_project; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: work_project_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: work_project_series; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: work_project_series_assignment; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: work_project_series_assignment_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: work_project_series_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: work_project_series_enrollment; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: work_project_series_enrollment_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: work_project_series_metric; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: work_project_series_metric_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: work_project_series_node_link; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: work_project_series_node_link_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: work_project_series_schema; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: work_project_series_schema_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: work_schema_closure; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: work_schema_closure_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: work_schema_node; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: work_schema_node_assignment; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: work_schema_node_assignment_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: work_schema_node_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: work_task; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: work_task_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: work_task_series; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: work_task_series_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: work_task_series_unit; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: work_task_series_unit_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: work_task_series_unit_enrollment; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: work_task_series_unit_enrollment_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: work_task_type; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: work_task_type_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: work_task_type_closure; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: work_task_type_closure_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: work_task_type_cycle_layer_exclusion; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: work_task_type_cycle_layer_exclusion_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: work_task_type_resource_requirement; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: work_task_type_resource_requirement_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: work_task_utilization; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: work_task_utilization_aud; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Name: asset_classification_item_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.asset_classification_item_seq', 1, false);


--
-- Name: asset_closure_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.asset_closure_seq', 1, false);


--
-- Name: asset_role_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.asset_role_seq', 1, false);


--
-- Name: asset_role_type_closure_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.asset_role_type_closure_seq', 1, false);


--
-- Name: asset_role_type_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.asset_role_type_seq', 1, false);


--
-- Name: asset_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.asset_seq', 1, false);


--
-- Name: asset_type_closure_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.asset_type_closure_seq', 1, false);


--
-- Name: asset_type_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.asset_type_seq', 1, false);


--
-- Name: bandwidth_feasibility_layer_item_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.bandwidth_feasibility_layer_item_seq', 1, false);


--
-- Name: bandwidth_feasibility_layer_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.bandwidth_feasibility_layer_seq', 1, false);


--
-- Name: carousel_group_option_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.carousel_group_option_seq', 1, false);


--
-- Name: carousel_option_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.carousel_option_seq', 1, false);


--
-- Name: carousel_order_item_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.carousel_order_item_seq', 1, false);


--
-- Name: cycle_layer_item_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.cycle_layer_item_seq', 1, false);


--
-- Name: cycle_layer_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.cycle_layer_seq', 1, false);


--
-- Name: cycle_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.cycle_seq', 1, false);


--
-- Name: cycle_subspan_group_snapshot_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.cycle_subspan_group_snapshot_seq', 1, false);


--
-- Name: cycle_subspan_join_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.cycle_subspan_join_seq', 1, false);


--
-- Name: cycle_subspan_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.cycle_subspan_seq', 1, false);


--
-- Name: delivery_allocation_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.delivery_allocation_seq', 1, false);


--
-- Name: delivery_validation_type_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.delivery_validation_type_seq', 1, false);


--
-- Name: event_attendance_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.event_attendance_seq', 1, false);


--
-- Name: event_reason_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.event_reason_seq', 1, false);


--
-- Name: feasibility_report_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.feasibility_report_seq', 1, false);


--
-- Name: force_graph_attributes_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.force_graph_attributes_seq', 1, false);


--
-- Name: interaction_based_validation_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.interaction_based_validation_seq', 1, false);


--
-- Name: knowledge_domain_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.knowledge_domain_seq', 1, false);


--
-- Name: knowledge_level_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.knowledge_level_seq', 1, false);


--
-- Name: node_assignment_feasibility_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.node_assignment_feasibility_seq', 1, false);


--
-- Name: node_cycle_feasibility_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.node_cycle_feasibility_seq', 1, false);


--
-- Name: organization_relationship_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.organization_relationship_seq', 1, false);


--
-- Name: organization_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.organization_seq', 1, false);


--
-- Name: organization_type_closure_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.organization_type_closure_seq', 1, false);


--
-- Name: organization_type_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.organization_type_seq', 1, false);


--
-- Name: outcome_based_validation_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.outcome_based_validation_seq', 1, false);


--
-- Name: party_graph_node_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.party_graph_node_seq', 1, false);


--
-- Name: party_graph_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.party_graph_seq', 1, false);


--
-- Name: party_relationship_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.party_relationship_seq', 1, false);


--
-- Name: party_relationship_type_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.party_relationship_type_seq', 1, false);


--
-- Name: party_role_relationship_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.party_role_relationship_seq', 1, false);


--
-- Name: party_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.party_seq', 1, false);


--
-- Name: person_name_join_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.person_name_join_seq', 1, false);


--
-- Name: person_name_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.person_name_seq', 1, false);


--
-- Name: person_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.person_seq', 1, false);


--
-- Name: provider_role_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.provider_role_seq', 1, false);


--
-- Name: provider_role_type_classification_item_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.provider_role_type_classification_item_seq', 1, false);


--
-- Name: provider_role_type_closure_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.provider_role_type_closure_seq', 1, false);


--
-- Name: provider_role_type_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.provider_role_type_seq', 1, false);


--
-- Name: resource_requirement_item_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.resource_requirement_item_seq', 1, false);


--
-- Name: revinfo_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.revinfo_seq', 1, false);


--
-- Name: role_availability_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.role_availability_seq', 1, false);


--
-- Name: role_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.role_seq', 1, false);


--
-- Name: schedule_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.schedule_seq', 1, false);


--
-- Name: service_category_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.service_category_seq', 1, false);


--
-- Name: static_delivery_allocation_item_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.static_delivery_allocation_item_seq', 1, false);


--
-- Name: static_delivery_allocation_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.static_delivery_allocation_seq', 1, false);


--
-- Name: task_sequence_schema_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.task_sequence_schema_seq', 1, false);


--
-- Name: task_type_classification_feasibility_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.task_type_classification_feasibility_seq', 1, false);


--
-- Name: task_type_classification_item_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.task_type_classification_item_seq', 1, false);


--
-- Name: task_type_classification_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.task_type_classification_seq', 1, false);


--
-- Name: time_division_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.time_division_id_seq', 1, false);


--
-- Name: time_span_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.time_span_seq', 1, false);


--
-- Name: user_role_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.user_role_seq', 1, false);


--
-- Name: user_role_type_closure_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.user_role_type_closure_seq', 1, false);


--
-- Name: user_role_type_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.user_role_type_seq', 1, false);


--
-- Name: work_project_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.work_project_seq', 1, false);


--
-- Name: work_project_series_assignment_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.work_project_series_assignment_seq', 1, false);


--
-- Name: work_project_series_enrollment_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.work_project_series_enrollment_seq', 1, false);


--
-- Name: work_project_series_metric_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.work_project_series_metric_seq', 1, false);


--
-- Name: work_project_series_node_link_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.work_project_series_node_link_seq', 1, false);


--
-- Name: work_schema_closure_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.work_schema_closure_seq', 1, false);


--
-- Name: work_schema_node_assignment_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.work_schema_node_assignment_seq', 1, false);


--
-- Name: work_schema_node_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.work_schema_node_seq', 1, false);


--
-- Name: work_task_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.work_task_seq', 1, false);


--
-- Name: work_task_series_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.work_task_series_seq', 1, false);


--
-- Name: work_task_series_unit_enrollment_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.work_task_series_unit_enrollment_seq', 1, false);


--
-- Name: work_task_series_unit_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.work_task_series_unit_seq', 1, false);


--
-- Name: work_task_type_closure_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.work_task_type_closure_seq', 1, false);


--
-- Name: work_task_type_cycle_layer_exclusion_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.work_task_type_cycle_layer_exclusion_seq', 1, false);


--
-- Name: work_task_type_resource_requirement_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.work_task_type_resource_requirement_seq', 1, false);


--
-- Name: work_task_type_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.work_task_type_seq', 1, false);


--
-- Name: work_task_utilization_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.work_task_utilization_seq', 1, false);


--
-- Name: asset_aud asset_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.asset_aud
    ADD CONSTRAINT asset_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: asset_classification_item asset_classification_item_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.asset_classification_item
    ADD CONSTRAINT asset_classification_item_pkey PRIMARY KEY (id);


--
-- Name: asset_closure_aud asset_closure_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.asset_closure_aud
    ADD CONSTRAINT asset_closure_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: asset_closure asset_closure_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.asset_closure
    ADD CONSTRAINT asset_closure_pkey PRIMARY KEY (id);


--
-- Name: asset asset_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.asset
    ADD CONSTRAINT asset_pkey PRIMARY KEY (id);


--
-- Name: asset_role_aud asset_role_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.asset_role_aud
    ADD CONSTRAINT asset_role_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: asset_role asset_role_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.asset_role
    ADD CONSTRAINT asset_role_pkey PRIMARY KEY (id);


--
-- Name: asset_role_type_aud asset_role_type_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.asset_role_type_aud
    ADD CONSTRAINT asset_role_type_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: asset_role_type_closure_aud asset_role_type_closure_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.asset_role_type_closure_aud
    ADD CONSTRAINT asset_role_type_closure_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: asset_role_type_closure asset_role_type_closure_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.asset_role_type_closure
    ADD CONSTRAINT asset_role_type_closure_pkey PRIMARY KEY (id);


--
-- Name: asset_role_type asset_role_type_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.asset_role_type
    ADD CONSTRAINT asset_role_type_pkey PRIMARY KEY (id);


--
-- Name: asset_role_work_task_suitability_aud asset_role_work_task_suitability_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.asset_role_work_task_suitability_aud
    ADD CONSTRAINT asset_role_work_task_suitability_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: asset_role_work_task_suitability asset_role_work_task_suitability_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.asset_role_work_task_suitability
    ADD CONSTRAINT asset_role_work_task_suitability_pkey PRIMARY KEY (id);


--
-- Name: asset_type_aud asset_type_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.asset_type_aud
    ADD CONSTRAINT asset_type_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: asset_type_closure_aud asset_type_closure_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.asset_type_closure_aud
    ADD CONSTRAINT asset_type_closure_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: asset_type_closure asset_type_closure_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.asset_type_closure
    ADD CONSTRAINT asset_type_closure_pkey PRIMARY KEY (id);


--
-- Name: asset_type asset_type_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.asset_type
    ADD CONSTRAINT asset_type_pkey PRIMARY KEY (id);


--
-- Name: bandwidth_feasibility_layer_item bandwidth_feasibility_layer_item_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.bandwidth_feasibility_layer_item
    ADD CONSTRAINT bandwidth_feasibility_layer_item_pkey PRIMARY KEY (id);


--
-- Name: bandwidth_feasibility_layer bandwidth_feasibility_layer_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.bandwidth_feasibility_layer
    ADD CONSTRAINT bandwidth_feasibility_layer_pkey PRIMARY KEY (id);


--
-- Name: build_metric build_metric_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.build_metric
    ADD CONSTRAINT build_metric_pkey PRIMARY KEY (id);


--
-- Name: calendar_aud calendar_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.calendar_aud
    ADD CONSTRAINT calendar_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: calendar calendar_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.calendar
    ADD CONSTRAINT calendar_pkey PRIMARY KEY (id);


--
-- Name: carousel_aud carousel_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.carousel_aud
    ADD CONSTRAINT carousel_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: carousel_group_aud carousel_group_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.carousel_group_aud
    ADD CONSTRAINT carousel_group_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: carousel_group_option_aud carousel_group_option_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.carousel_group_option_aud
    ADD CONSTRAINT carousel_group_option_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: carousel_group_option carousel_group_option_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.carousel_group_option
    ADD CONSTRAINT carousel_group_option_pkey PRIMARY KEY (id);


--
-- Name: carousel_group carousel_group_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.carousel_group
    ADD CONSTRAINT carousel_group_pkey PRIMARY KEY (id);


--
-- Name: carousel_option_aud carousel_option_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.carousel_option_aud
    ADD CONSTRAINT carousel_option_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: carousel_option carousel_option_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.carousel_option
    ADD CONSTRAINT carousel_option_pkey PRIMARY KEY (id);


--
-- Name: carousel_order_aud carousel_order_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.carousel_order_aud
    ADD CONSTRAINT carousel_order_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: carousel_order_item_aud carousel_order_item_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.carousel_order_item_aud
    ADD CONSTRAINT carousel_order_item_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: carousel_order_item carousel_order_item_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.carousel_order_item
    ADD CONSTRAINT carousel_order_item_pkey PRIMARY KEY (id);


--
-- Name: carousel_order carousel_order_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.carousel_order
    ADD CONSTRAINT carousel_order_pkey PRIMARY KEY (id);


--
-- Name: carousel carousel_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.carousel
    ADD CONSTRAINT carousel_pkey PRIMARY KEY (id);


--
-- Name: cycle_aud cycle_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.cycle_aud
    ADD CONSTRAINT cycle_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: cycle_layer_aud cycle_layer_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.cycle_layer_aud
    ADD CONSTRAINT cycle_layer_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: cycle_layer_item_aud cycle_layer_item_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.cycle_layer_item_aud
    ADD CONSTRAINT cycle_layer_item_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: cycle_layer_item cycle_layer_item_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.cycle_layer_item
    ADD CONSTRAINT cycle_layer_item_pkey PRIMARY KEY (id);


--
-- Name: cycle_layer cycle_layer_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.cycle_layer
    ADD CONSTRAINT cycle_layer_pkey PRIMARY KEY (id);


--
-- Name: cycle cycle_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.cycle
    ADD CONSTRAINT cycle_pkey PRIMARY KEY (id);


--
-- Name: cycle_subspan_aud cycle_subspan_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.cycle_subspan_aud
    ADD CONSTRAINT cycle_subspan_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: cycle_subspan_group_aud cycle_subspan_group_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.cycle_subspan_group_aud
    ADD CONSTRAINT cycle_subspan_group_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: cycle_subspan_group cycle_subspan_group_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.cycle_subspan_group
    ADD CONSTRAINT cycle_subspan_group_pkey PRIMARY KEY (id);


--
-- Name: cycle_subspan_group_snapshot cycle_subspan_group_snapshot_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.cycle_subspan_group_snapshot
    ADD CONSTRAINT cycle_subspan_group_snapshot_pkey PRIMARY KEY (id);


--
-- Name: cycle_subspan_join_aud cycle_subspan_join_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.cycle_subspan_join_aud
    ADD CONSTRAINT cycle_subspan_join_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: cycle_subspan_join cycle_subspan_join_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.cycle_subspan_join
    ADD CONSTRAINT cycle_subspan_join_pkey PRIMARY KEY (id);


--
-- Name: cycle_subspan cycle_subspan_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.cycle_subspan
    ADD CONSTRAINT cycle_subspan_pkey PRIMARY KEY (id);


--
-- Name: delivery_allocation_aud delivery_allocation_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.delivery_allocation_aud
    ADD CONSTRAINT delivery_allocation_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: delivery_allocation delivery_allocation_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.delivery_allocation
    ADD CONSTRAINT delivery_allocation_pkey PRIMARY KEY (id);


--
-- Name: delivery_validation_type delivery_validation_type_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.delivery_validation_type
    ADD CONSTRAINT delivery_validation_type_pkey PRIMARY KEY (id);


--
-- Name: event_attendance_aud event_attendance_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.event_attendance_aud
    ADD CONSTRAINT event_attendance_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: event_attendance event_attendance_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.event_attendance
    ADD CONSTRAINT event_attendance_pkey PRIMARY KEY (id);


--
-- Name: event_aud event_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.event_aud
    ADD CONSTRAINT event_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: event event_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.event
    ADD CONSTRAINT event_pkey PRIMARY KEY (id);


--
-- Name: event_reason_aud event_reason_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.event_reason_aud
    ADD CONSTRAINT event_reason_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: event_reason event_reason_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.event_reason
    ADD CONSTRAINT event_reason_pkey PRIMARY KEY (id);


--
-- Name: feasibility_report feasibility_report_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.feasibility_report
    ADD CONSTRAINT feasibility_report_pkey PRIMARY KEY (id);


--
-- Name: flyway_schema_history flyway_schema_history_pk; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.flyway_schema_history
    ADD CONSTRAINT flyway_schema_history_pk PRIMARY KEY (installed_rank);


--
-- Name: force_graph_attributes force_graph_attributes_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.force_graph_attributes
    ADD CONSTRAINT force_graph_attributes_pkey PRIMARY KEY (id);


--
-- Name: interaction_based_validation interaction_based_validation_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.interaction_based_validation
    ADD CONSTRAINT interaction_based_validation_pkey PRIMARY KEY (id);


--
-- Name: knowledge_domain knowledge_domain_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.knowledge_domain
    ADD CONSTRAINT knowledge_domain_pkey PRIMARY KEY (id);


--
-- Name: knowledge_level knowledge_level_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.knowledge_level
    ADD CONSTRAINT knowledge_level_pkey PRIMARY KEY (id);


--
-- Name: node_assignment_feasibility node_assignment_feasibility_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.node_assignment_feasibility
    ADD CONSTRAINT node_assignment_feasibility_pkey PRIMARY KEY (id);


--
-- Name: node_cycle_feasibility node_cycle_feasibility_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.node_cycle_feasibility
    ADD CONSTRAINT node_cycle_feasibility_pkey PRIMARY KEY (id);


--
-- Name: organization_aud organization_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.organization_aud
    ADD CONSTRAINT organization_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: organization organization_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.organization
    ADD CONSTRAINT organization_pkey PRIMARY KEY (id);


--
-- Name: organization_relationship_aud organization_relationship_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.organization_relationship_aud
    ADD CONSTRAINT organization_relationship_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: organization_relationship organization_relationship_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.organization_relationship
    ADD CONSTRAINT organization_relationship_pkey PRIMARY KEY (id);


--
-- Name: organization_type_closure organization_type_closure_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.organization_type_closure
    ADD CONSTRAINT organization_type_closure_pkey PRIMARY KEY (id);


--
-- Name: organization_type organization_type_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.organization_type
    ADD CONSTRAINT organization_type_pkey PRIMARY KEY (id);


--
-- Name: outcome_based_validation outcome_based_validation_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.outcome_based_validation
    ADD CONSTRAINT outcome_based_validation_pkey PRIMARY KEY (id);


--
-- Name: party_aud party_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.party_aud
    ADD CONSTRAINT party_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: party_graph_node_aud party_graph_node_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.party_graph_node_aud
    ADD CONSTRAINT party_graph_node_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: party_graph_node party_graph_node_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.party_graph_node
    ADD CONSTRAINT party_graph_node_pkey PRIMARY KEY (id);


--
-- Name: party_graph party_graph_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.party_graph
    ADD CONSTRAINT party_graph_pkey PRIMARY KEY (id);


--
-- Name: party party_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.party
    ADD CONSTRAINT party_pkey PRIMARY KEY (id);


--
-- Name: party_relationship_aud party_relationship_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.party_relationship_aud
    ADD CONSTRAINT party_relationship_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: party_relationship party_relationship_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.party_relationship
    ADD CONSTRAINT party_relationship_pkey PRIMARY KEY (id);


--
-- Name: party_relationship_type party_relationship_type_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.party_relationship_type
    ADD CONSTRAINT party_relationship_type_pkey PRIMARY KEY (id);


--
-- Name: party_role_relationship_aud party_role_relationship_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.party_role_relationship_aud
    ADD CONSTRAINT party_role_relationship_aud_pkey PRIMARY KEY (rev, party_role_relationship_id);


--
-- Name: party_role_relationship party_role_relationship_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.party_role_relationship
    ADD CONSTRAINT party_role_relationship_pkey PRIMARY KEY (party_role_relationship_id);


--
-- Name: person_aud person_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.person_aud
    ADD CONSTRAINT person_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: person_name_aud person_name_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.person_name_aud
    ADD CONSTRAINT person_name_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: person_name_join_aud person_name_join_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.person_name_join_aud
    ADD CONSTRAINT person_name_join_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: person_name_join person_name_join_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.person_name_join
    ADD CONSTRAINT person_name_join_pkey PRIMARY KEY (id);


--
-- Name: person_name person_name_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.person_name
    ADD CONSTRAINT person_name_pkey PRIMARY KEY (id);


--
-- Name: person person_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.person
    ADD CONSTRAINT person_pkey PRIMARY KEY (id);


--
-- Name: provider_role_aud provider_role_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.provider_role_aud
    ADD CONSTRAINT provider_role_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: provider_role provider_role_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.provider_role
    ADD CONSTRAINT provider_role_pkey PRIMARY KEY (id);


--
-- Name: provider_role_type_aud provider_role_type_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.provider_role_type_aud
    ADD CONSTRAINT provider_role_type_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: provider_role_type_classification_item provider_role_type_classification_item_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.provider_role_type_classification_item
    ADD CONSTRAINT provider_role_type_classification_item_pkey PRIMARY KEY (id);


--
-- Name: provider_role_type_closure_aud provider_role_type_closure_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.provider_role_type_closure_aud
    ADD CONSTRAINT provider_role_type_closure_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: provider_role_type_closure provider_role_type_closure_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.provider_role_type_closure
    ADD CONSTRAINT provider_role_type_closure_pkey PRIMARY KEY (id);


--
-- Name: provider_role_type provider_role_type_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.provider_role_type
    ADD CONSTRAINT provider_role_type_pkey PRIMARY KEY (id);


--
-- Name: provider_role_type_work_task_type_suitability_aud provider_role_type_work_task_type_suitability_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.provider_role_type_work_task_type_suitability_aud
    ADD CONSTRAINT provider_role_type_work_task_type_suitability_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: provider_role_type_work_task_type_suitability provider_role_type_work_task_type_suitability_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.provider_role_type_work_task_type_suitability
    ADD CONSTRAINT provider_role_type_work_task_type_suitability_pkey PRIMARY KEY (id);


--
-- Name: queue_tree_node queue_tree_node_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.queue_tree_node
    ADD CONSTRAINT queue_tree_node_pkey PRIMARY KEY (id);


--
-- Name: resource_requirement_item_aud resource_requirement_item_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.resource_requirement_item_aud
    ADD CONSTRAINT resource_requirement_item_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: resource_requirement_item resource_requirement_item_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.resource_requirement_item
    ADD CONSTRAINT resource_requirement_item_pkey PRIMARY KEY (id);


--
-- Name: revinfo revinfo_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.revinfo
    ADD CONSTRAINT revinfo_pkey PRIMARY KEY (rev);


--
-- Name: role_aud role_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.role_aud
    ADD CONSTRAINT role_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: role_availability_aud role_availability_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.role_availability_aud
    ADD CONSTRAINT role_availability_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: role_availability role_availability_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.role_availability
    ADD CONSTRAINT role_availability_pkey PRIMARY KEY (id);


--
-- Name: role role_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.role
    ADD CONSTRAINT role_pkey PRIMARY KEY (id);


--
-- Name: schedule_aud schedule_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.schedule_aud
    ADD CONSTRAINT schedule_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: schedule schedule_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.schedule
    ADD CONSTRAINT schedule_pkey PRIMARY KEY (id);


--
-- Name: service_category service_category_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.service_category
    ADD CONSTRAINT service_category_pkey PRIMARY KEY (id);


--
-- Name: static_delivery_allocation_aud static_delivery_allocation_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.static_delivery_allocation_aud
    ADD CONSTRAINT static_delivery_allocation_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: static_delivery_allocation_item_aud static_delivery_allocation_item_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.static_delivery_allocation_item_aud
    ADD CONSTRAINT static_delivery_allocation_item_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: static_delivery_allocation_item static_delivery_allocation_item_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.static_delivery_allocation_item
    ADD CONSTRAINT static_delivery_allocation_item_pkey PRIMARY KEY (id);


--
-- Name: static_delivery_allocation static_delivery_allocation_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.static_delivery_allocation
    ADD CONSTRAINT static_delivery_allocation_pkey PRIMARY KEY (id);


--
-- Name: task_sequence_schema_aud task_sequence_schema_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.task_sequence_schema_aud
    ADD CONSTRAINT task_sequence_schema_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: task_sequence_schema_item_aud task_sequence_schema_item_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.task_sequence_schema_item_aud
    ADD CONSTRAINT task_sequence_schema_item_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: task_sequence_schema_item task_sequence_schema_item_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.task_sequence_schema_item
    ADD CONSTRAINT task_sequence_schema_item_pkey PRIMARY KEY (id);


--
-- Name: task_sequence_schema task_sequence_schema_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.task_sequence_schema
    ADD CONSTRAINT task_sequence_schema_pkey PRIMARY KEY (id);


--
-- Name: task_type_classification_feasibility task_type_classification_feasibility_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.task_type_classification_feasibility
    ADD CONSTRAINT task_type_classification_feasibility_pkey PRIMARY KEY (id);


--
-- Name: task_type_classification_item task_type_classification_item_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.task_type_classification_item
    ADD CONSTRAINT task_type_classification_item_pkey PRIMARY KEY (id);


--
-- Name: task_type_classification task_type_classification_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.task_type_classification
    ADD CONSTRAINT task_type_classification_pkey PRIMARY KEY (id);


--
-- Name: time_division_aud time_division_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.time_division_aud
    ADD CONSTRAINT time_division_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: time_division time_division_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.time_division
    ADD CONSTRAINT time_division_pkey PRIMARY KEY (id);


--
-- Name: time_span_aud time_span_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.time_span_aud
    ADD CONSTRAINT time_span_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: time_span time_span_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.time_span
    ADD CONSTRAINT time_span_pkey PRIMARY KEY (id);


--
-- Name: carousel_option uc_322e3c8699d376f5cf37717f9; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.carousel_option
    ADD CONSTRAINT uc_322e3c8699d376f5cf37717f9 UNIQUE (carousel_id, work_project_series_schema_id);


--
-- Name: asset_closure uc_asset_closure; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.asset_closure
    ADD CONSTRAINT uc_asset_closure UNIQUE (child_id, depth);


--
-- Name: asset_role_work_task_suitability uc_asset_role_type_work_task_type_suitability; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.asset_role_work_task_suitability
    ADD CONSTRAINT uc_asset_role_type_work_task_type_suitability UNIQUE (asset_role_type_id, work_task_type_id, asset_id);


--
-- Name: asset_role_type_closure uc_assetroletypeclosure; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.asset_role_type_closure
    ADD CONSTRAINT uc_assetroletypeclosure UNIQUE (parent_id, child_id);


--
-- Name: bandwidth_feasibility_layer uc_bandwidth_feasibility_layer; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.bandwidth_feasibility_layer
    ADD CONSTRAINT uc_bandwidth_feasibility_layer UNIQUE (task_type_classification_feasibility_id, layer_ordinal);


--
-- Name: carousel_group_option uc_carousel_group_option; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.carousel_group_option
    ADD CONSTRAINT uc_carousel_group_option UNIQUE (carousel_group_id, work_project_series_schema_id);


--
-- Name: carousel_order uc_carouselorder; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.carousel_order
    ADD CONSTRAINT uc_carouselorder UNIQUE (carousel_group_id, user_role_id);


--
-- Name: carousel_order_item uc_carouselorderitem; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.carousel_order_item
    ADD CONSTRAINT uc_carouselorderitem UNIQUE (carousel_order_id, work_project_series_schema_id);


--
-- Name: cycle_subspan_join uc_cycle_subspan_join; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.cycle_subspan_join
    ADD CONSTRAINT uc_cycle_subspan_join UNIQUE (cycle_subspan_id, cycle_subspan_group_id);


--
-- Name: cycle_subspan uc_cycle_subspan_time_span_id; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.cycle_subspan
    ADD CONSTRAINT uc_cycle_subspan_time_span_id UNIQUE (timespan_id, zero_indexed_cycle_day, cycle_id);


--
-- Name: cycle_layer_item uc_cyclelayeritem; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.cycle_layer_item
    ADD CONSTRAINT uc_cyclelayeritem UNIQUE (cycle_layer_id, cycle_subspan_group_id);


--
-- Name: event_attendance uc_event_attendance; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.event_attendance
    ADD CONSTRAINT uc_event_attendance UNIQUE (party_id, event_id);


--
-- Name: cycle_subspan_group_snapshot uc_feasibility_report_size_constraint; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.cycle_subspan_group_snapshot
    ADD CONSTRAINT uc_feasibility_report_size_constraint UNIQUE (feasibility_report_id, size);


--
-- Name: carousel_order uc_id; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.carousel_order
    ADD CONSTRAINT uc_id UNIQUE (user_role_id);


--
-- Name: knowledge_level uc_knowledge_level; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.knowledge_level
    ADD CONSTRAINT uc_knowledge_level UNIQUE (level_ordinal, service_category_id);


--
-- Name: knowledge_domain uc_knowledgedomain; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.knowledge_domain
    ADD CONSTRAINT uc_knowledgedomain UNIQUE (service_category_id, name);


--
-- Name: cycle_subspan_group_snapshot uc_node_assignment_size_constraint; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.cycle_subspan_group_snapshot
    ADD CONSTRAINT uc_node_assignment_size_constraint UNIQUE (node_assignment_feasibility_id, size);


--
-- Name: node_cycle_feasibility uc_node_cycle_feasibility; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.node_cycle_feasibility
    ADD CONSTRAINT uc_node_cycle_feasibility UNIQUE (work_schema_node_id, feasibility_report_id);


--
-- Name: cycle_subspan_group_snapshot uc_node_cycle_size_constraint; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.cycle_subspan_group_snapshot
    ADD CONSTRAINT uc_node_cycle_size_constraint UNIQUE (node_cycle_feasibility_id, size);


--
-- Name: organization_relationship uc_organization_relationship; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.organization_relationship
    ADD CONSTRAINT uc_organization_relationship UNIQUE (parent_id, child_id);


--
-- Name: organization_type_closure uc_organization_type_closure; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.organization_type_closure
    ADD CONSTRAINT uc_organization_type_closure UNIQUE (parent_id, child_id);


--
-- Name: organization_type uc_organization_type_name; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.organization_type
    ADD CONSTRAINT uc_organization_type_name UNIQUE (name);


--
-- Name: party_relationship_type uc_party_relationship_type_name; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.party_relationship_type
    ADD CONSTRAINT uc_party_relationship_type_name UNIQUE (name);


--
-- Name: person_name_join uc_personnamejoin_person_id; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.person_name_join
    ADD CONSTRAINT uc_personnamejoin_person_id UNIQUE (person_id, name_ordinal);


--
-- Name: role_availability uc_provider_availability; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.role_availability
    ADD CONSTRAINT uc_provider_availability UNIQUE (party_id, cycle_subspan_id);


--
-- Name: provider_role_type_work_task_type_suitability uc_provider_role_type_work_task_type_suitability; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.provider_role_type_work_task_type_suitability
    ADD CONSTRAINT uc_provider_role_type_work_task_type_suitability UNIQUE (party_id, provider_role_type_id, work_task_type_id);


--
-- Name: queue_tree_node uc_queue_tree_node_node_number; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.queue_tree_node
    ADD CONSTRAINT uc_queue_tree_node_node_number UNIQUE (node_number, build_metric_id);


--
-- Name: resource_requirement_item uc_resource_requirement_item_asset; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.resource_requirement_item
    ADD CONSTRAINT uc_resource_requirement_item_asset UNIQUE (work_task_type_resource_requirement_id, asset_role_type_id);


--
-- Name: resource_requirement_item uc_resource_requirement_item_provider; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.resource_requirement_item
    ADD CONSTRAINT uc_resource_requirement_item_provider UNIQUE (work_task_type_resource_requirement_id, provider_role_type_id);


--
-- Name: static_delivery_allocation uc_staticdeliveryallocation; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.static_delivery_allocation
    ADD CONSTRAINT uc_staticdeliveryallocation UNIQUE (cycle_id, delivery_allocation_id);


--
-- Name: static_delivery_allocation_item uc_staticdeliveryallocationitem; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.static_delivery_allocation_item
    ADD CONSTRAINT uc_staticdeliveryallocationitem UNIQUE (static_delivery_allocation_id, cycle_subspan_group_id);


--
-- Name: task_type_classification_item uc_task_type_classification_item; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.task_type_classification_item
    ADD CONSTRAINT uc_task_type_classification_item UNIQUE (task_type_classification_id, work_task_type_id);


--
-- Name: time_division uc_time_division_instant; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.time_division
    ADD CONSTRAINT uc_time_division_instant UNIQUE (instant);


--
-- Name: time_span uc_timespan_start_time_id; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.time_span
    ADD CONSTRAINT uc_timespan_start_time_id UNIQUE (start_time_division_id, end_time_division_id);


--
-- Name: work_project_series_assignment uc_work_project_series_assignment_work_project_series; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_project_series_assignment
    ADD CONSTRAINT uc_work_project_series_assignment_work_project_series UNIQUE (work_project_series_id);


--
-- Name: work_project_series_metric uc_work_project_series_metric; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_project_series_metric
    ADD CONSTRAINT uc_work_project_series_metric UNIQUE (work_project_series_id, cycle_subspan_group_id);


--
-- Name: work_project_series_node_link uc_work_project_series_node_link; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_project_series_node_link
    ADD CONSTRAINT uc_work_project_series_node_link UNIQUE (queue_tree_node_id, work_project_series_id, outcome_id);


--
-- Name: work_schema_closure uc_work_schema_closure; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_schema_closure
    ADD CONSTRAINT uc_work_schema_closure UNIQUE (parent_id, child_id);


--
-- Name: work_schema_closure uc_work_schema_closure_depth; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_schema_closure
    ADD CONSTRAINT uc_work_schema_closure_depth UNIQUE (depth, child_id);


--
-- Name: work_task_series_unit uc_work_task_series_unit; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_task_series_unit
    ADD CONSTRAINT uc_work_task_series_unit UNIQUE (schedule_id, cycle_subspan_id, party_id);


--
-- Name: work_task_series_unit_enrollment uc_work_task_series_unit_enrollment; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_task_series_unit_enrollment
    ADD CONSTRAINT uc_work_task_series_unit_enrollment UNIQUE (schedule_id, cycle_subspan_id, party_id);


--
-- Name: work_task_type_cycle_layer_exclusion uc_work_task_type_cycle_layer_exclusion; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_task_type_cycle_layer_exclusion
    ADD CONSTRAINT uc_work_task_type_cycle_layer_exclusion UNIQUE (work_task_type_id, cycle_layer_id);


--
-- Name: work_task_type uc_worktasktype_short_code; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_task_type
    ADD CONSTRAINT uc_worktasktype_short_code UNIQUE (short_code, knowledge_level_id);


--
-- Name: work_task_series uk2vneqkos5bg8ljs0p41fb6ium; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_task_series
    ADD CONSTRAINT uk2vneqkos5bg8ljs0p41fb6ium UNIQUE (work_project_series_id, cycle_subspan_group_id);


--
-- Name: asset_type uk44v8iavhqtak53klgwng3oq53; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.asset_type
    ADD CONSTRAINT uk44v8iavhqtak53klgwng3oq53 UNIQUE (name, is_moveable);


--
-- Name: party_graph uk_194x9f0i09kpfgpxcbf06fqe4; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.party_graph
    ADD CONSTRAINT uk_194x9f0i09kpfgpxcbf06fqe4 UNIQUE (graph_name);


--
-- Name: carousel_group uk_38f579q4phl1ae8ned6kd4hr1; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.carousel_group
    ADD CONSTRAINT uk_38f579q4phl1ae8ned6kd4hr1 UNIQUE (work_schema_node_id);


--
-- Name: work_project_series uk_4y4mg9kqghxcxlq1p76qxpm2c; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_project_series
    ADD CONSTRAINT uk_4y4mg9kqghxcxlq1p76qxpm2c UNIQUE (work_project_series_assignment_id);


--
-- Name: work_schema_node uk_6mknhwbxh0k33q8l7s0hlvdry; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_schema_node
    ADD CONSTRAINT uk_6mknhwbxh0k33q8l7s0hlvdry UNIQUE (carousel_id);


--
-- Name: user_role_type uk_79s1j33rumgvxa5pin8inxtun; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.user_role_type
    ADD CONSTRAINT uk_79s1j33rumgvxa5pin8inxtun UNIQUE (name);


--
-- Name: carousel_group uk_7s0o1q8326qyohcs3oonwlfyi; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.carousel_group
    ADD CONSTRAINT uk_7s0o1q8326qyohcs3oonwlfyi UNIQUE (name);


--
-- Name: work_schema_node uk_87m69e9940hc4hqcr39cyf3la; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_schema_node
    ADD CONSTRAINT uk_87m69e9940hc4hqcr39cyf3la UNIQUE (name);


--
-- Name: organization uk_8j5y8ipk73yx2joy9yr653c9t; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.organization
    ADD CONSTRAINT uk_8j5y8ipk73yx2joy9yr653c9t UNIQUE (name);


--
-- Name: work_task_type uk_a3s0otqjny7km1irnsglorrbq; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_task_type
    ADD CONSTRAINT uk_a3s0otqjny7km1irnsglorrbq UNIQUE (name);


--
-- Name: carousel uk_a6m92qo1dcwfxvyyv0ea2rksx; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.carousel
    ADD CONSTRAINT uk_a6m92qo1dcwfxvyyv0ea2rksx UNIQUE (work_schema_node_id);


--
-- Name: carousel_option uk_dhkbhoibgjgtyokpblap6wtbj; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.carousel_option
    ADD CONSTRAINT uk_dhkbhoibgjgtyokpblap6wtbj UNIQUE (work_schema_node_id);


--
-- Name: asset_type uk_fgsmmxsmptuq7xuyw2pryk0ya; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.asset_type
    ADD CONSTRAINT uk_fgsmmxsmptuq7xuyw2pryk0ya UNIQUE (name);


--
-- Name: provider_role_type uk_hsdk7ptp1lbs7le4jp6l61k6n; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.provider_role_type
    ADD CONSTRAINT uk_hsdk7ptp1lbs7le4jp6l61k6n UNIQUE (name);


--
-- Name: work_schema_node_assignment uk_i6j5exhsmdne13386pnt15oam; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_schema_node_assignment
    ADD CONSTRAINT uk_i6j5exhsmdne13386pnt15oam UNIQUE (organization_id);


--
-- Name: work_schema_node uk_k3nh0gwm69n5jgudjaib24rxg; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_schema_node
    ADD CONSTRAINT uk_k3nh0gwm69n5jgudjaib24rxg UNIQUE (carousel_option_id);


--
-- Name: task_sequence_schema uk_ld71rv2q6hoqfmut3evgmcxlb; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.task_sequence_schema
    ADD CONSTRAINT uk_ld71rv2q6hoqfmut3evgmcxlb UNIQUE (name);


--
-- Name: party_graph uk_lek3pyabh0vcbive7noy1ocp6; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.party_graph
    ADD CONSTRAINT uk_lek3pyabh0vcbive7noy1ocp6 UNIQUE (representative_node_id);


--
-- Name: build_metric uk_pau8ratosx5sog1ypwad585to; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.build_metric
    ADD CONSTRAINT uk_pau8ratosx5sog1ypwad585to UNIQUE (schedule_id);


--
-- Name: work_schema_node uk_pi3x0ljnabgtbrttvamktb51s; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_schema_node
    ADD CONSTRAINT uk_pi3x0ljnabgtbrttvamktb51s UNIQUE (carousel_group_id);


--
-- Name: asset uk_qn47dne4f1vrw5sy5o4b9yvgl; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.asset
    ADD CONSTRAINT uk_qn47dne4f1vrw5sy5o4b9yvgl UNIQUE (asset_code);


--
-- Name: service_category uk_rq4iui706ylaju1tyhc8j6wo4; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.service_category
    ADD CONSTRAINT uk_rq4iui706ylaju1tyhc8j6wo4 UNIQUE (name);


--
-- Name: asset_role_type uk_sn9r18oya00mtsf8hnxdh32rc; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.asset_role_type
    ADD CONSTRAINT uk_sn9r18oya00mtsf8hnxdh32rc UNIQUE (name);


--
-- Name: knowledge_level ukfrdkhw4yw341akfjh82hfbt8u; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.knowledge_level
    ADD CONSTRAINT ukfrdkhw4yw341akfjh82hfbt8u UNIQUE (name);


--
-- Name: party_role_relationship ukjorl8bf8xpcvdo485sfjcudxg; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.party_role_relationship
    ADD CONSTRAINT ukjorl8bf8xpcvdo485sfjcudxg UNIQUE (from_party_role, to_party_role, service_product_type, name);


--
-- Name: party_relationship uknq82xteab42g654k6fgcitlmf; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.party_relationship
    ADD CONSTRAINT uknq82xteab42g654k6fgcitlmf UNIQUE (child_id, parent_id, party_relationship_type, name);


--
-- Name: work_task_type_closure ukruayk8ag23wij47krjgqkoyp6; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_task_type_closure
    ADD CONSTRAINT ukruayk8ag23wij47krjgqkoyp6 UNIQUE (child, parent);


--
-- Name: user_role_aud user_role_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.user_role_aud
    ADD CONSTRAINT user_role_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: user_role user_role_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.user_role
    ADD CONSTRAINT user_role_pkey PRIMARY KEY (id);


--
-- Name: user_role_type_aud user_role_type_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.user_role_type_aud
    ADD CONSTRAINT user_role_type_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: user_role_type_closure_aud user_role_type_closure_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.user_role_type_closure_aud
    ADD CONSTRAINT user_role_type_closure_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: user_role_type_closure user_role_type_closure_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.user_role_type_closure
    ADD CONSTRAINT user_role_type_closure_pkey PRIMARY KEY (id);


--
-- Name: user_role_type user_role_type_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.user_role_type
    ADD CONSTRAINT user_role_type_pkey PRIMARY KEY (id);


--
-- Name: work_project_aud work_project_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_project_aud
    ADD CONSTRAINT work_project_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: work_project work_project_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_project
    ADD CONSTRAINT work_project_pkey PRIMARY KEY (id);


--
-- Name: work_project_series_assignment_aud work_project_series_assignment_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_project_series_assignment_aud
    ADD CONSTRAINT work_project_series_assignment_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: work_project_series_assignment work_project_series_assignment_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_project_series_assignment
    ADD CONSTRAINT work_project_series_assignment_pkey PRIMARY KEY (id);


--
-- Name: work_project_series_aud work_project_series_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_project_series_aud
    ADD CONSTRAINT work_project_series_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: work_project_series_enrollment_aud work_project_series_enrollment_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_project_series_enrollment_aud
    ADD CONSTRAINT work_project_series_enrollment_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: work_project_series_enrollment work_project_series_enrollment_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_project_series_enrollment
    ADD CONSTRAINT work_project_series_enrollment_pkey PRIMARY KEY (id);


--
-- Name: work_project_series_metric_aud work_project_series_metric_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_project_series_metric_aud
    ADD CONSTRAINT work_project_series_metric_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: work_project_series_metric work_project_series_metric_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_project_series_metric
    ADD CONSTRAINT work_project_series_metric_pkey PRIMARY KEY (id);


--
-- Name: work_project_series_node_link_aud work_project_series_node_link_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_project_series_node_link_aud
    ADD CONSTRAINT work_project_series_node_link_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: work_project_series_node_link work_project_series_node_link_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_project_series_node_link
    ADD CONSTRAINT work_project_series_node_link_pkey PRIMARY KEY (id);


--
-- Name: work_project_series work_project_series_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_project_series
    ADD CONSTRAINT work_project_series_pkey PRIMARY KEY (id);


--
-- Name: work_project_series_schema_aud work_project_series_schema_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_project_series_schema_aud
    ADD CONSTRAINT work_project_series_schema_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: work_project_series_schema work_project_series_schema_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_project_series_schema
    ADD CONSTRAINT work_project_series_schema_pkey PRIMARY KEY (id);


--
-- Name: work_schema_closure_aud work_schema_closure_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_schema_closure_aud
    ADD CONSTRAINT work_schema_closure_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: work_schema_closure work_schema_closure_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_schema_closure
    ADD CONSTRAINT work_schema_closure_pkey PRIMARY KEY (id);


--
-- Name: work_schema_node_assignment_aud work_schema_node_assignment_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_schema_node_assignment_aud
    ADD CONSTRAINT work_schema_node_assignment_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: work_schema_node_assignment work_schema_node_assignment_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_schema_node_assignment
    ADD CONSTRAINT work_schema_node_assignment_pkey PRIMARY KEY (id);


--
-- Name: work_schema_node_aud work_schema_node_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_schema_node_aud
    ADD CONSTRAINT work_schema_node_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: work_schema_node work_schema_node_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_schema_node
    ADD CONSTRAINT work_schema_node_pkey PRIMARY KEY (id);


--
-- Name: work_task_aud work_task_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_task_aud
    ADD CONSTRAINT work_task_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: work_task work_task_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_task
    ADD CONSTRAINT work_task_pkey PRIMARY KEY (id);


--
-- Name: work_task_series_aud work_task_series_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_task_series_aud
    ADD CONSTRAINT work_task_series_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: work_task_series work_task_series_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_task_series
    ADD CONSTRAINT work_task_series_pkey PRIMARY KEY (id);


--
-- Name: work_task_series_unit_aud work_task_series_unit_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_task_series_unit_aud
    ADD CONSTRAINT work_task_series_unit_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: work_task_series_unit_enrollment_aud work_task_series_unit_enrollment_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_task_series_unit_enrollment_aud
    ADD CONSTRAINT work_task_series_unit_enrollment_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: work_task_series_unit_enrollment work_task_series_unit_enrollment_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_task_series_unit_enrollment
    ADD CONSTRAINT work_task_series_unit_enrollment_pkey PRIMARY KEY (id);


--
-- Name: work_task_series_unit work_task_series_unit_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_task_series_unit
    ADD CONSTRAINT work_task_series_unit_pkey PRIMARY KEY (id);


--
-- Name: work_task_type_aud work_task_type_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_task_type_aud
    ADD CONSTRAINT work_task_type_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: work_task_type_closure_aud work_task_type_closure_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_task_type_closure_aud
    ADD CONSTRAINT work_task_type_closure_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: work_task_type_closure work_task_type_closure_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_task_type_closure
    ADD CONSTRAINT work_task_type_closure_pkey PRIMARY KEY (id);


--
-- Name: work_task_type_cycle_layer_exclusion_aud work_task_type_cycle_layer_exclusion_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_task_type_cycle_layer_exclusion_aud
    ADD CONSTRAINT work_task_type_cycle_layer_exclusion_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: work_task_type_cycle_layer_exclusion work_task_type_cycle_layer_exclusion_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_task_type_cycle_layer_exclusion
    ADD CONSTRAINT work_task_type_cycle_layer_exclusion_pkey PRIMARY KEY (id);


--
-- Name: work_task_type work_task_type_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_task_type
    ADD CONSTRAINT work_task_type_pkey PRIMARY KEY (id);


--
-- Name: work_task_type_resource_requirement_aud work_task_type_resource_requirement_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_task_type_resource_requirement_aud
    ADD CONSTRAINT work_task_type_resource_requirement_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: work_task_type_resource_requirement work_task_type_resource_requirement_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_task_type_resource_requirement
    ADD CONSTRAINT work_task_type_resource_requirement_pkey PRIMARY KEY (id);


--
-- Name: work_task_utilization_aud work_task_utilization_aud_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_task_utilization_aud
    ADD CONSTRAINT work_task_utilization_aud_pkey PRIMARY KEY (rev, id);


--
-- Name: work_task_utilization work_task_utilization_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_task_utilization
    ADD CONSTRAINT work_task_utilization_pkey PRIMARY KEY (id);


--
-- Name: flyway_schema_history_s_idx; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX flyway_schema_history_s_idx ON public.flyway_schema_history USING btree (success);


--
-- Name: delivery_allocation_aud fk11lnr889qsym3kc2aop8u8xg7; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.delivery_allocation_aud
    ADD CONSTRAINT fk11lnr889qsym3kc2aop8u8xg7 FOREIGN KEY (rev) REFERENCES public.revinfo(rev);


--
-- Name: person_name_join_aud fk11pmu2krxuat4smf7x7yrpjqw; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.person_name_join_aud
    ADD CONSTRAINT fk11pmu2krxuat4smf7x7yrpjqw FOREIGN KEY (rev) REFERENCES public.revinfo(rev);


--
-- Name: work_task_series fk1bev9snpt3subw7vghcvu49y3; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_task_series
    ADD CONSTRAINT fk1bev9snpt3subw7vghcvu49y3 FOREIGN KEY (work_project_series_id) REFERENCES public.work_project_series(id);


--
-- Name: work_schema_node_assignment fk1civhwjtnclt77f4jltmvgapf; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_schema_node_assignment
    ADD CONSTRAINT fk1civhwjtnclt77f4jltmvgapf FOREIGN KEY (work_schema_node_id) REFERENCES public.work_schema_node(id);


--
-- Name: asset_closure fk1inxq59vcgrq9tancblfqf3u0; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.asset_closure
    ADD CONSTRAINT fk1inxq59vcgrq9tancblfqf3u0 FOREIGN KEY (parent_id) REFERENCES public.asset(id);


--
-- Name: time_span fk1nx1kojf2pqixq1utoqvkj56i; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.time_span
    ADD CONSTRAINT fk1nx1kojf2pqixq1utoqvkj56i FOREIGN KEY (start_time_division_id) REFERENCES public.time_division(id);


--
-- Name: provider_role_type_classification_item fk1qnei2v2xwr3j1osnid96ccwk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.provider_role_type_classification_item
    ADD CONSTRAINT fk1qnei2v2xwr3j1osnid96ccwk FOREIGN KEY (task_type_classification_id) REFERENCES public.task_type_classification(id);


--
-- Name: build_metric fk1s4njuiw81n6ur0pa7po38xbl; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.build_metric
    ADD CONSTRAINT fk1s4njuiw81n6ur0pa7po38xbl FOREIGN KEY (schedule_id) REFERENCES public.schedule(id);


--
-- Name: work_task_type_resource_requirement_aud fk1wo3yyf72cdqmwkxu23ay5a75; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_task_type_resource_requirement_aud
    ADD CONSTRAINT fk1wo3yyf72cdqmwkxu23ay5a75 FOREIGN KEY (rev) REFERENCES public.revinfo(rev);


--
-- Name: work_task_series_unit_enrollment fk1xchvbews2pgirb1m9w6b1gws; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_task_series_unit_enrollment
    ADD CONSTRAINT fk1xchvbews2pgirb1m9w6b1gws FOREIGN KEY (user_role_id) REFERENCES public.user_role(id);


--
-- Name: asset_type_closure fk21v3vjtaklgkked4tj1t7rlq5; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.asset_type_closure
    ADD CONSTRAINT fk21v3vjtaklgkked4tj1t7rlq5 FOREIGN KEY (child_id) REFERENCES public.asset_type(id);


--
-- Name: work_task fk21wesbhvu091b77mx80xjhufj; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_task
    ADD CONSTRAINT fk21wesbhvu091b77mx80xjhufj FOREIGN KEY (work_project_id) REFERENCES public.work_project(id);


--
-- Name: bandwidth_feasibility_layer fk21xicn4t3853uppl9xp1h0wmf; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.bandwidth_feasibility_layer
    ADD CONSTRAINT fk21xicn4t3853uppl9xp1h0wmf FOREIGN KEY (task_type_classification_feasibility_id) REFERENCES public.task_type_classification_feasibility(id);


--
-- Name: work_task_series fk26xvrxrop6qf7phsbog8rej5b; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_task_series
    ADD CONSTRAINT fk26xvrxrop6qf7phsbog8rej5b FOREIGN KEY (work_task_type_id) REFERENCES public.work_task_type(id);


--
-- Name: cycle_subspan_group_snapshot fk29uck0hbs8pfcs1kdbfb2gkpg; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.cycle_subspan_group_snapshot
    ADD CONSTRAINT fk29uck0hbs8pfcs1kdbfb2gkpg FOREIGN KEY (node_assignment_feasibility_id) REFERENCES public.node_assignment_feasibility(id);


--
-- Name: cycle_subspan_group_aud fk2cjooi96sgelfww06evjx1o8k; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.cycle_subspan_group_aud
    ADD CONSTRAINT fk2cjooi96sgelfww06evjx1o8k FOREIGN KEY (rev) REFERENCES public.revinfo(rev);


--
-- Name: event_reason_aud fk2g8s4ufqcxulnb53q5hxjeipx; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.event_reason_aud
    ADD CONSTRAINT fk2g8s4ufqcxulnb53q5hxjeipx FOREIGN KEY (rev) REFERENCES public.revinfo(rev);


--
-- Name: asset_type_closure fk2hl3k5t3bpsxwlrd25s22t2iy; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.asset_type_closure
    ADD CONSTRAINT fk2hl3k5t3bpsxwlrd25s22t2iy FOREIGN KEY (parent_id) REFERENCES public.asset_type(id);


--
-- Name: carousel_order_item fk2s0bv3j9ul6l6lxartoubut75; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.carousel_order_item
    ADD CONSTRAINT fk2s0bv3j9ul6l6lxartoubut75 FOREIGN KEY (work_project_series_schema_id) REFERENCES public.work_project_series_schema(id);


--
-- Name: carousel_group_option fk2yfc3n3r6j6y2936bnrw4etw3; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.carousel_group_option
    ADD CONSTRAINT fk2yfc3n3r6j6y2936bnrw4etw3 FOREIGN KEY (carousel_group_id) REFERENCES public.carousel_group(id);


--
-- Name: carousel fk32vc0nkxf2k2cnohx0e7uk23o; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.carousel
    ADD CONSTRAINT fk32vc0nkxf2k2cnohx0e7uk23o FOREIGN KEY (carousel_group_id) REFERENCES public.carousel_group(id);


--
-- Name: cycle_subspan_group_snapshot fk34bah1ap1ssd5aedl3swpn3vf; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.cycle_subspan_group_snapshot
    ADD CONSTRAINT fk34bah1ap1ssd5aedl3swpn3vf FOREIGN KEY (node_cycle_feasibility_id) REFERENCES public.node_cycle_feasibility(id);


--
-- Name: work_task_series fk39xeu53od8sfofsov7a5vhwkc; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_task_series
    ADD CONSTRAINT fk39xeu53od8sfofsov7a5vhwkc FOREIGN KEY (provider_party_role_id) REFERENCES public.provider_role(id);


--
-- Name: node_assignment_feasibility fk3fwfcbal8rdlbonw8ghu97x6f; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.node_assignment_feasibility
    ADD CONSTRAINT fk3fwfcbal8rdlbonw8ghu97x6f FOREIGN KEY (feasibility_report_id) REFERENCES public.feasibility_report(id);


--
-- Name: static_delivery_allocation fk43j1fybfakpvn5dp4sit41owk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.static_delivery_allocation
    ADD CONSTRAINT fk43j1fybfakpvn5dp4sit41owk FOREIGN KEY (cycle_id) REFERENCES public.cycle(id);


--
-- Name: bandwidth_feasibility_layer_item fk44bwwskcl6x9fws36er6agwij; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.bandwidth_feasibility_layer_item
    ADD CONSTRAINT fk44bwwskcl6x9fws36er6agwij FOREIGN KEY (task_type_classification_id) REFERENCES public.task_type_classification(id);


--
-- Name: user_role_type_closure_aud fk47uhdoacd06mqynus23rtcig3; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.user_role_type_closure_aud
    ADD CONSTRAINT fk47uhdoacd06mqynus23rtcig3 FOREIGN KEY (rev) REFERENCES public.revinfo(rev);


--
-- Name: party_relationship fk4cevb3la08fvp6gni0h3c3xc4; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.party_relationship
    ADD CONSTRAINT fk4cevb3la08fvp6gni0h3c3xc4 FOREIGN KEY (parent_id) REFERENCES public.party_graph_node(id);


--
-- Name: carousel_order_item fk4gib4rm4sjceiwkqvy3qvkv6l; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.carousel_order_item
    ADD CONSTRAINT fk4gib4rm4sjceiwkqvy3qvkv6l FOREIGN KEY (carousel_order_id) REFERENCES public.carousel_order(id);


--
-- Name: resource_requirement_item_aud fk4juowbbkl467s8b8gtw3v0ikg; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.resource_requirement_item_aud
    ADD CONSTRAINT fk4juowbbkl467s8b8gtw3v0ikg FOREIGN KEY (rev) REFERENCES public.revinfo(rev);


--
-- Name: work_task_type_cycle_layer_exclusion fk4k07svi17of4cfaemlmm8k31f; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_task_type_cycle_layer_exclusion
    ADD CONSTRAINT fk4k07svi17of4cfaemlmm8k31f FOREIGN KEY (cycle_layer_id) REFERENCES public.cycle_layer(id);


--
-- Name: person fk4ll9qeohxl5nsu8odm8qqwof3; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.person
    ADD CONSTRAINT fk4ll9qeohxl5nsu8odm8qqwof3 FOREIGN KEY (id) REFERENCES public.party(id);


--
-- Name: party_graph_node fk4nb9gw6a3m6ghb5f1ux440a9e; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.party_graph_node
    ADD CONSTRAINT fk4nb9gw6a3m6ghb5f1ux440a9e FOREIGN KEY (party_id) REFERENCES public.party(id);


--
-- Name: work_schema_node_assignment fk4rxo5j1a4lbcx8965wrhqeabs; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_schema_node_assignment
    ADD CONSTRAINT fk4rxo5j1a4lbcx8965wrhqeabs FOREIGN KEY (organization_id) REFERENCES public.organization(id);


--
-- Name: work_task_type fk4wx13qebouwa3servhbd1h0yt; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_task_type
    ADD CONSTRAINT fk4wx13qebouwa3servhbd1h0yt FOREIGN KEY (validation_type_id) REFERENCES public.delivery_validation_type(id);


--
-- Name: asset_closure fk4x9bff7y1x2ambk6xp5yuhuo3; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.asset_closure
    ADD CONSTRAINT fk4x9bff7y1x2ambk6xp5yuhuo3 FOREIGN KEY (child_id) REFERENCES public.asset(id);


--
-- Name: party_relationship fk4xg561rxjakxuv7unxlso1l3c; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.party_relationship
    ADD CONSTRAINT fk4xg561rxjakxuv7unxlso1l3c FOREIGN KEY (party_relationship_type) REFERENCES public.party_relationship_type(id);


--
-- Name: static_delivery_allocation_item_aud fk567753v2gomis0q4j1lc86djt; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.static_delivery_allocation_item_aud
    ADD CONSTRAINT fk567753v2gomis0q4j1lc86djt FOREIGN KEY (rev) REFERENCES public.revinfo(rev);


--
-- Name: party_graph fk5iigdxddf5qcvei3ajuudtgpp; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.party_graph
    ADD CONSTRAINT fk5iigdxddf5qcvei3ajuudtgpp FOREIGN KEY (representative_node_id) REFERENCES public.party_graph_node(id);


--
-- Name: event_attendance fk5lbaba092ogjeodk1ill2dx2c; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.event_attendance
    ADD CONSTRAINT fk5lbaba092ogjeodk1ill2dx2c FOREIGN KEY (event_id) REFERENCES public.event(id);


--
-- Name: person_name_aud fk5oea5un8qhlq8loifu36m8i1v; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.person_name_aud
    ADD CONSTRAINT fk5oea5un8qhlq8loifu36m8i1v FOREIGN KEY (rev) REFERENCES public.revinfo(rev);


--
-- Name: provider_role fk5vxvded6ms8k9fri0rbmu8itk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.provider_role
    ADD CONSTRAINT fk5vxvded6ms8k9fri0rbmu8itk FOREIGN KEY (party_id) REFERENCES public.party(id);


--
-- Name: node_cycle_feasibility fk62wjqj4js6bvk2lyboo246x2d; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.node_cycle_feasibility
    ADD CONSTRAINT fk62wjqj4js6bvk2lyboo246x2d FOREIGN KEY (feasibility_report_id) REFERENCES public.feasibility_report(id);


--
-- Name: work_project_series fk65djneptpef6t78aqltsdaybw; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_project_series
    ADD CONSTRAINT fk65djneptpef6t78aqltsdaybw FOREIGN KEY (work_project_series_schema) REFERENCES public.work_project_series_schema(id);


--
-- Name: event_attendance fk660v9btd0us2k4jftb76yti75; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.event_attendance
    ADD CONSTRAINT fk660v9btd0us2k4jftb76yti75 FOREIGN KEY (party_id) REFERENCES public.party(id);


--
-- Name: task_sequence_schema_item fk67d7jdwomnxfdwiur1k84o028; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.task_sequence_schema_item
    ADD CONSTRAINT fk67d7jdwomnxfdwiur1k84o028 FOREIGN KEY (task_sequence_schema_id) REFERENCES public.task_sequence_schema(id);


--
-- Name: work_project_series_enrollment fk6clvlq7wngh7om3y2f2hikeed; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_project_series_enrollment
    ADD CONSTRAINT fk6clvlq7wngh7om3y2f2hikeed FOREIGN KEY (work_project_series_id) REFERENCES public.work_project_series(id);


--
-- Name: work_task_type_cycle_layer_exclusion_aud fk6cw48ofmp7l5cgfwcmvasvjy8; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_task_type_cycle_layer_exclusion_aud
    ADD CONSTRAINT fk6cw48ofmp7l5cgfwcmvasvjy8 FOREIGN KEY (rev) REFERENCES public.revinfo(rev);


--
-- Name: party_role_relationship fk6jgcbc8ns3x7s5glhcsk50pme; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.party_role_relationship
    ADD CONSTRAINT fk6jgcbc8ns3x7s5glhcsk50pme FOREIGN KEY (service_product_type) REFERENCES public.work_task_type(id);


--
-- Name: provider_role fk6kjh4h1gb166yyiss0j6mbqkx; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.provider_role
    ADD CONSTRAINT fk6kjh4h1gb166yyiss0j6mbqkx FOREIGN KEY (knowledge_domain_id) REFERENCES public.knowledge_domain(id);


--
-- Name: work_task_utilization fk6q3en6ql7qmil2amno1p89btp; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_task_utilization
    ADD CONSTRAINT fk6q3en6ql7qmil2amno1p89btp FOREIGN KEY (asset_role_id) REFERENCES public.asset_role(id);


--
-- Name: provider_role fk6vmpo2ytyh735pckfgw2svl60; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.provider_role
    ADD CONSTRAINT fk6vmpo2ytyh735pckfgw2svl60 FOREIGN KEY (id) REFERENCES public.role(id);


--
-- Name: work_schema_node fk6vvpgynek3jw659f2rb6kt37x; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_schema_node
    ADD CONSTRAINT fk6vvpgynek3jw659f2rb6kt37x FOREIGN KEY (knowledge_domain_id) REFERENCES public.knowledge_domain(id);


--
-- Name: work_task_series_unit_enrollment fk7a0mjwduh1407glgbnp87m3s0; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_task_series_unit_enrollment
    ADD CONSTRAINT fk7a0mjwduh1407glgbnp87m3s0 FOREIGN KEY (schedule_id) REFERENCES public.schedule(id);


--
-- Name: queue_tree_node fk7eeeihyr50p5i4a4ctxp339n8; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.queue_tree_node
    ADD CONSTRAINT fk7eeeihyr50p5i4a4ctxp339n8 FOREIGN KEY (build_metric_id) REFERENCES public.build_metric(id);


--
-- Name: work_task_utilization_aud fk7hp49afxkvh2lgrb2ib4ovr1i; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_task_utilization_aud
    ADD CONSTRAINT fk7hp49afxkvh2lgrb2ib4ovr1i FOREIGN KEY (rev) REFERENCES public.revinfo(rev);


--
-- Name: resource_requirement_item fk7ibwpel06qtfc9beea5ayjfqn; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.resource_requirement_item
    ADD CONSTRAINT fk7ibwpel06qtfc9beea5ayjfqn FOREIGN KEY (asset_role_type_id) REFERENCES public.asset_role_type(id);


--
-- Name: work_task_series_unit_enrollment_aud fk7jrjycmysp8wq8ggdlxjtm749; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_task_series_unit_enrollment_aud
    ADD CONSTRAINT fk7jrjycmysp8wq8ggdlxjtm749 FOREIGN KEY (rev) REFERENCES public.revinfo(rev);


--
-- Name: carousel_group_option_aud fk7uh59jda424j8barsyjaw2gcc; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.carousel_group_option_aud
    ADD CONSTRAINT fk7uh59jda424j8barsyjaw2gcc FOREIGN KEY (rev) REFERENCES public.revinfo(rev);


--
-- Name: user_role fk8cvi1qb0hkga7suu4edxawwau; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.user_role
    ADD CONSTRAINT fk8cvi1qb0hkga7suu4edxawwau FOREIGN KEY (id) REFERENCES public.role(id);


--
-- Name: static_delivery_allocation_item fk8gv24rf55349ikb4s3l8k30mt; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.static_delivery_allocation_item
    ADD CONSTRAINT fk8gv24rf55349ikb4s3l8k30mt FOREIGN KEY (static_delivery_allocation_id) REFERENCES public.static_delivery_allocation(id);


--
-- Name: task_type_classification_feasibility fk8il9wue00syim8bw1rxg2e70r; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.task_type_classification_feasibility
    ADD CONSTRAINT fk8il9wue00syim8bw1rxg2e70r FOREIGN KEY (feasibility_report_id) REFERENCES public.feasibility_report(id);


--
-- Name: outcome_based_validation fk8iqpqxvngdpytgpqpoyo3knep; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.outcome_based_validation
    ADD CONSTRAINT fk8iqpqxvngdpytgpqpoyo3knep FOREIGN KEY (id) REFERENCES public.delivery_validation_type(id);


--
-- Name: asset_role_work_task_suitability_aud fk8kkx302xmnedc8ullhier5q2u; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.asset_role_work_task_suitability_aud
    ADD CONSTRAINT fk8kkx302xmnedc8ullhier5q2u FOREIGN KEY (rev) REFERENCES public.revinfo(rev);


--
-- Name: role_availability fk8v7vx9mu1nu99en04ikb457mr; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.role_availability
    ADD CONSTRAINT fk8v7vx9mu1nu99en04ikb457mr FOREIGN KEY (party_id) REFERENCES public.party(id);


--
-- Name: work_project_series_node_link_aud fk9cy69swjfoam470ha63x4qg08; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_project_series_node_link_aud
    ADD CONSTRAINT fk9cy69swjfoam470ha63x4qg08 FOREIGN KEY (rev) REFERENCES public.revinfo(rev);


--
-- Name: party_relationship fk9g63va0udjvmmxuno25gj64s8; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.party_relationship
    ADD CONSTRAINT fk9g63va0udjvmmxuno25gj64s8 FOREIGN KEY (child_id) REFERENCES public.party_graph_node(id);


--
-- Name: time_span fk9hrv0atkebwmrjja59tol25fm; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.time_span
    ADD CONSTRAINT fk9hrv0atkebwmrjja59tol25fm FOREIGN KEY (end_time_division_id) REFERENCES public.time_division(id);


--
-- Name: work_schema_node fk9u9aoolpd0pf41r24hruulrgw; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_schema_node
    ADD CONSTRAINT fk9u9aoolpd0pf41r24hruulrgw FOREIGN KEY (carousel_id) REFERENCES public.carousel(id);


--
-- Name: carousel_option fk_carousel_option_on_workprojectseriesschema; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.carousel_option
    ADD CONSTRAINT fk_carousel_option_on_workprojectseriesschema FOREIGN KEY (work_project_series_schema_id) REFERENCES public.work_project_series_schema(id);


--
-- Name: cycle_subspan fk_cycle_subspan_on_timespan; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.cycle_subspan
    ADD CONSTRAINT fk_cycle_subspan_on_timespan FOREIGN KEY (time_span_id) REFERENCES public.time_span(id);


--
-- Name: organization_aud fk_organization_aud_on_idre; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.organization_aud
    ADD CONSTRAINT fk_organization_aud_on_idre FOREIGN KEY (id, rev) REFERENCES public.party_aud(id, rev);


--
-- Name: party_relationship_type fk_party_relationship_type_on_parenttype; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.party_relationship_type
    ADD CONSTRAINT fk_party_relationship_type_on_parenttype FOREIGN KEY (parent_type_id) REFERENCES public.party_relationship_type(id);


--
-- Name: person_aud fk_person_aud_on_idre; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.person_aud
    ADD CONSTRAINT fk_person_aud_on_idre FOREIGN KEY (id, rev) REFERENCES public.party_aud(id, rev);


--
-- Name: provider_role_aud fk_provider_role_aud_on_idre; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.provider_role_aud
    ADD CONSTRAINT fk_provider_role_aud_on_idre FOREIGN KEY (id, rev) REFERENCES public.role_aud(id, rev);


--
-- Name: user_role_aud fk_user_role_aud_on_idre; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.user_role_aud
    ADD CONSTRAINT fk_user_role_aud_on_idre FOREIGN KEY (id, rev) REFERENCES public.role_aud(id, rev);


--
-- Name: work_project_series_assignment fk_work_project_series_assignment_on_work_project_series; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_project_series_assignment
    ADD CONSTRAINT fk_work_project_series_assignment_on_work_project_series FOREIGN KEY (work_project_series_id) REFERENCES public.work_project_series(id);


--
-- Name: work_task_aud fk_work_task_aud_on_idre; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_task_aud
    ADD CONSTRAINT fk_work_task_aud_on_idre FOREIGN KEY (id, rev) REFERENCES public.event_reason_aud(id, rev);


--
-- Name: task_type_classification_item fka2u997hu9tx7x7b6ncnevt0gw; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.task_type_classification_item
    ADD CONSTRAINT fka2u997hu9tx7x7b6ncnevt0gw FOREIGN KEY (task_type_classification_id) REFERENCES public.task_type_classification(id);


--
-- Name: party_role_relationship fka4xnt3q04geeb2c9mnh2b6yxn; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.party_role_relationship
    ADD CONSTRAINT fka4xnt3q04geeb2c9mnh2b6yxn FOREIGN KEY (to_party_role) REFERENCES public.user_role(id);


--
-- Name: carousel_group fka57kfmig0dilljajk38elm464; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.carousel_group
    ADD CONSTRAINT fka57kfmig0dilljajk38elm464 FOREIGN KEY (knowledge_level_id) REFERENCES public.knowledge_level(id);


--
-- Name: carousel_order fkag2m882x6cuf9le2sy0vvd4ug; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.carousel_order
    ADD CONSTRAINT fkag2m882x6cuf9le2sy0vvd4ug FOREIGN KEY (user_role_id) REFERENCES public.user_role(id);


--
-- Name: organization fkailb6lqw031h08ofia5xhhlcp; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.organization
    ADD CONSTRAINT fkailb6lqw031h08ofia5xhhlcp FOREIGN KEY (id) REFERENCES public.party(id);


--
-- Name: party_relationship_aud fkb1fnd4b3224ivw3ppmno15u48; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.party_relationship_aud
    ADD CONSTRAINT fkb1fnd4b3224ivw3ppmno15u48 FOREIGN KEY (rev) REFERENCES public.revinfo(rev);


--
-- Name: schedule_aud fkb4kd92pp77djv7467du29s2mg; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.schedule_aud
    ADD CONSTRAINT fkb4kd92pp77djv7467du29s2mg FOREIGN KEY (rev) REFERENCES public.revinfo(rev);


--
-- Name: provider_role_type_classification_item fkb5p7ggveirp8fskuto38tlipv; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.provider_role_type_classification_item
    ADD CONSTRAINT fkb5p7ggveirp8fskuto38tlipv FOREIGN KEY (party_id) REFERENCES public.party(id);


--
-- Name: user_role fkb8wkpxc7n0nnjrpp845sc0u4e; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.user_role
    ADD CONSTRAINT fkb8wkpxc7n0nnjrpp845sc0u4e FOREIGN KEY (party_id) REFERENCES public.party(id);


--
-- Name: work_schema_node_assignment_aud fkbcejjf0rf7rg7wl11nbhqh3g0; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_schema_node_assignment_aud
    ADD CONSTRAINT fkbcejjf0rf7rg7wl11nbhqh3g0 FOREIGN KEY (rev) REFERENCES public.revinfo(rev);


--
-- Name: asset_type_closure_aud fkbis58oem3f8o5w9bjtbx036d4; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.asset_type_closure_aud
    ADD CONSTRAINT fkbis58oem3f8o5w9bjtbx036d4 FOREIGN KEY (rev) REFERENCES public.revinfo(rev);


--
-- Name: cycle_layer fkblax0wkq84jysbna4jg9ch0k7; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.cycle_layer
    ADD CONSTRAINT fkblax0wkq84jysbna4jg9ch0k7 FOREIGN KEY (cycle_id) REFERENCES public.cycle(id);


--
-- Name: feasibility_report fkbmflrsk5gf0isc8qh74jvur3t; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.feasibility_report
    ADD CONSTRAINT fkbmflrsk5gf0isc8qh74jvur3t FOREIGN KEY (cycle_id) REFERENCES public.cycle(id);


--
-- Name: node_cycle_feasibility fkbn6s12cmqmkik42gu9ogc7cd2; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.node_cycle_feasibility
    ADD CONSTRAINT fkbn6s12cmqmkik42gu9ogc7cd2 FOREIGN KEY (work_schema_node_id) REFERENCES public.work_schema_node(id);


--
-- Name: carousel_aud fkbqkfvpod1kkow10rgybqbg0j6; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.carousel_aud
    ADD CONSTRAINT fkbqkfvpod1kkow10rgybqbg0j6 FOREIGN KEY (rev) REFERENCES public.revinfo(rev);


--
-- Name: person_name_join fkbxwye4d0b0cm7hn8ytlt6bakh; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.person_name_join
    ADD CONSTRAINT fkbxwye4d0b0cm7hn8ytlt6bakh FOREIGN KEY (person_name_id) REFERENCES public.person_name(id);


--
-- Name: carousel fkc1vb2lota26c00asnoct8maay; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.carousel
    ADD CONSTRAINT fkc1vb2lota26c00asnoct8maay FOREIGN KEY (work_schema_node_id) REFERENCES public.work_schema_node(id);


--
-- Name: organization_relationship_aud fkc7cv2p8n1r4mvt8e6yo6wv0ub; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.organization_relationship_aud
    ADD CONSTRAINT fkc7cv2p8n1r4mvt8e6yo6wv0ub FOREIGN KEY (rev) REFERENCES public.revinfo(rev);


--
-- Name: cycle_subspan fkc8vyw6g7w8jkf8asn1hoogk7h; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.cycle_subspan
    ADD CONSTRAINT fkc8vyw6g7w8jkf8asn1hoogk7h FOREIGN KEY (cycle_id) REFERENCES public.cycle(id);


--
-- Name: work_task_series fkcic92uyf38k1lgxnkmy2u6bk3; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_task_series
    ADD CONSTRAINT fkcic92uyf38k1lgxnkmy2u6bk3 FOREIGN KEY (cycle_subspan_group_id) REFERENCES public.cycle_subspan_group(id);


--
-- Name: work_project_series_enrollment fkcllmt2eqlnxgh9mwoaprj8oe5; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_project_series_enrollment
    ADD CONSTRAINT fkcllmt2eqlnxgh9mwoaprj8oe5 FOREIGN KEY (user_party_role_id) REFERENCES public.user_role(id);


--
-- Name: cycle_layer_item fkcsx7klw0a90gi8504o4ip2d3n; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.cycle_layer_item
    ADD CONSTRAINT fkcsx7klw0a90gi8504o4ip2d3n FOREIGN KEY (cycle_layer_id) REFERENCES public.cycle_layer(id);


--
-- Name: work_schema_node_aud fkcxse1lkfcuikkaj7nqdp9vpsd; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_schema_node_aud
    ADD CONSTRAINT fkcxse1lkfcuikkaj7nqdp9vpsd FOREIGN KEY (rev) REFERENCES public.revinfo(rev);


--
-- Name: node_assignment_feasibility fkcxsnt0ilv1ax69l925mi0x8r1; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.node_assignment_feasibility
    ADD CONSTRAINT fkcxsnt0ilv1ax69l925mi0x8r1 FOREIGN KEY (work_schema_node_assignment_id) REFERENCES public.work_schema_node_assignment(id);


--
-- Name: organization fkd1x4jwxmdh2u6tjvv6qby4nro; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.organization
    ADD CONSTRAINT fkd1x4jwxmdh2u6tjvv6qby4nro FOREIGN KEY (type_id) REFERENCES public.organization_type(id);


--
-- Name: task_type_classification_feasibility fkd4ju1v5augjg03h7i85smihxy; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.task_type_classification_feasibility
    ADD CONSTRAINT fkd4ju1v5augjg03h7i85smihxy FOREIGN KEY (root_task_type_classification_id) REFERENCES public.task_type_classification(id);


--
-- Name: carousel_order_aud fkda16jwxmgpi84fjlqfjl3n9qo; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.carousel_order_aud
    ADD CONSTRAINT fkda16jwxmgpi84fjlqfjl3n9qo FOREIGN KEY (rev) REFERENCES public.revinfo(rev);


--
-- Name: provider_role_type_closure fkdd85lx1auyw0inlpjw1shcy4e; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.provider_role_type_closure
    ADD CONSTRAINT fkdd85lx1auyw0inlpjw1shcy4e FOREIGN KEY (child_id) REFERENCES public.provider_role_type(id);


--
-- Name: cycle_layer_item fkdeyn5gvuaex7iwrce4q6f5na1; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.cycle_layer_item
    ADD CONSTRAINT fkdeyn5gvuaex7iwrce4q6f5na1 FOREIGN KEY (cycle_subspan_group_id) REFERENCES public.cycle_subspan_group(id);


--
-- Name: user_role_type_closure fkdic0dsvtwe3f66g12ogoj0o4g; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.user_role_type_closure
    ADD CONSTRAINT fkdic0dsvtwe3f66g12ogoj0o4g FOREIGN KEY (parent_id) REFERENCES public.user_role_type(id);


--
-- Name: person_name_join fkdjxhx8v4h6uflx0bq62wxxffp; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.person_name_join
    ADD CONSTRAINT fkdjxhx8v4h6uflx0bq62wxxffp FOREIGN KEY (person_id) REFERENCES public.person(id);


--
-- Name: user_role_type_aud fkdlh4dcsnkday6afsvpp5i93ed; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.user_role_type_aud
    ADD CONSTRAINT fkdlh4dcsnkday6afsvpp5i93ed FOREIGN KEY (rev) REFERENCES public.revinfo(rev);


--
-- Name: work_task_type_aud fkdn7pgp1l0gwwhpo0c6bsrgwbj; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_task_type_aud
    ADD CONSTRAINT fkdn7pgp1l0gwwhpo0c6bsrgwbj FOREIGN KEY (rev) REFERENCES public.revinfo(rev);


--
-- Name: event fke3xt2it3915yyxawy2iss1u2r; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.event
    ADD CONSTRAINT fke3xt2it3915yyxawy2iss1u2r FOREIGN KEY (event_reason_id) REFERENCES public.event_reason(id);


--
-- Name: static_delivery_allocation fke43nedo0r5i701p52fm29s688; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.static_delivery_allocation
    ADD CONSTRAINT fke43nedo0r5i701p52fm29s688 FOREIGN KEY (delivery_allocation_id) REFERENCES public.delivery_allocation(id);


--
-- Name: provider_role fke9r5f2w32gmso7ssjf51suaxp; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.provider_role
    ADD CONSTRAINT fke9r5f2w32gmso7ssjf51suaxp FOREIGN KEY (type_id) REFERENCES public.provider_role_type(id);


--
-- Name: event fkedxgrsrumlvakiec6fag0js7x; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.event
    ADD CONSTRAINT fkedxgrsrumlvakiec6fag0js7x FOREIGN KEY (calendar_id) REFERENCES public.calendar(id);


--
-- Name: asset_role_type_closure fkeoh71vky1c3gulanuxvq1cqgc; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.asset_role_type_closure
    ADD CONSTRAINT fkeoh71vky1c3gulanuxvq1cqgc FOREIGN KEY (child_id) REFERENCES public.asset_role_type(id);


--
-- Name: work_task_type_cycle_layer_exclusion fkesrpnaubfquddkr224vy0nla7; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_task_type_cycle_layer_exclusion
    ADD CONSTRAINT fkesrpnaubfquddkr224vy0nla7 FOREIGN KEY (work_task_type_id) REFERENCES public.work_task_type(id);


--
-- Name: asset_type_aud fkew0seqk85hangu2jl674ftrk1; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.asset_type_aud
    ADD CONSTRAINT fkew0seqk85hangu2jl674ftrk1 FOREIGN KEY (rev) REFERENCES public.revinfo(rev);


--
-- Name: cycle_subspan_aud fkf0bstnricugq9cjham9keyv7e; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.cycle_subspan_aud
    ADD CONSTRAINT fkf0bstnricugq9cjham9keyv7e FOREIGN KEY (rev) REFERENCES public.revinfo(rev);


--
-- Name: provider_role_type_work_task_type_suitability fkf1ut209shlkdahc1ldibkdx5u; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.provider_role_type_work_task_type_suitability
    ADD CONSTRAINT fkf1ut209shlkdahc1ldibkdx5u FOREIGN KEY (work_task_type_id) REFERENCES public.work_task_type(id);


--
-- Name: cycle_subspan_join fkf27uc3vvu7v3m7vusra4bn3oi; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.cycle_subspan_join
    ADD CONSTRAINT fkf27uc3vvu7v3m7vusra4bn3oi FOREIGN KEY (cycle_subspan_group_id) REFERENCES public.cycle_subspan_group(id);


--
-- Name: work_project_series_metric_aud fkf2mwmfu37fnvtjvlw37pyik2d; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_project_series_metric_aud
    ADD CONSTRAINT fkf2mwmfu37fnvtjvlw37pyik2d FOREIGN KEY (rev) REFERENCES public.revinfo(rev);


--
-- Name: provider_role_type_aud fkf4d71a4t6anc8488lpyut9brv; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.provider_role_type_aud
    ADD CONSTRAINT fkf4d71a4t6anc8488lpyut9brv FOREIGN KEY (rev) REFERENCES public.revinfo(rev);


--
-- Name: provider_role_type_work_task_type_suitability fkfbbycb2u48hw85gexoyv4jlut; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.provider_role_type_work_task_type_suitability
    ADD CONSTRAINT fkfbbycb2u48hw85gexoyv4jlut FOREIGN KEY (provider_role_type_id) REFERENCES public.provider_role_type(id);


--
-- Name: work_task_series_aud fkfdj7kerry7dn4dw6qfhm4qeb8; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_task_series_aud
    ADD CONSTRAINT fkfdj7kerry7dn4dw6qfhm4qeb8 FOREIGN KEY (rev) REFERENCES public.revinfo(rev);


--
-- Name: work_project_series_assignment fkfdwx0ntdsmd87yg1j4erqkki5; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_project_series_assignment
    ADD CONSTRAINT fkfdwx0ntdsmd87yg1j4erqkki5 FOREIGN KEY (organization_id) REFERENCES public.organization(id);


--
-- Name: asset_role_work_task_suitability fkfe8bjydlrqxy19m9hq2q7pqf0; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.asset_role_work_task_suitability
    ADD CONSTRAINT fkfe8bjydlrqxy19m9hq2q7pqf0 FOREIGN KEY (asset_id) REFERENCES public.asset(id);


--
-- Name: schedule fkfexnjsmne6w7gn0nucc4iqtx2; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.schedule
    ADD CONSTRAINT fkfexnjsmne6w7gn0nucc4iqtx2 FOREIGN KEY (cycle_id) REFERENCES public.cycle(id);


--
-- Name: work_schema_node fkfh0d27tdu81cju6mbrdk1e2xq; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_schema_node
    ADD CONSTRAINT fkfh0d27tdu81cju6mbrdk1e2xq FOREIGN KEY (knowledge_level_id) REFERENCES public.knowledge_level(id);


--
-- Name: work_task_type fkflvqqbc203n0wcyq6s42tgcwy; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_task_type
    ADD CONSTRAINT fkflvqqbc203n0wcyq6s42tgcwy FOREIGN KEY (knowledge_domain_id) REFERENCES public.knowledge_domain(id);


--
-- Name: knowledge_level fkfqclim6up7d9rn5rjl0sg4wco; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.knowledge_level
    ADD CONSTRAINT fkfqclim6up7d9rn5rjl0sg4wco FOREIGN KEY (service_category_id) REFERENCES public.service_category(id);


--
-- Name: party_role_relationship fkfrwjfkkpkkwp5koooi0mchx0v; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.party_role_relationship
    ADD CONSTRAINT fkfrwjfkkpkkwp5koooi0mchx0v FOREIGN KEY (from_party_role) REFERENCES public.provider_role(id);


--
-- Name: work_task fkfscpbaujvjcj4m0hfegqd8tky; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_task
    ADD CONSTRAINT fkfscpbaujvjcj4m0hfegqd8tky FOREIGN KEY (type_id) REFERENCES public.work_task_type(id);


--
-- Name: work_project_series fkfyspmasb5wabmihdjmbochjet; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_project_series
    ADD CONSTRAINT fkfyspmasb5wabmihdjmbochjet FOREIGN KEY (schedule_id) REFERENCES public.schedule(id);


--
-- Name: work_project_series_assignment fkg8rmn2yem9r6alldc5aobidn4; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_project_series_assignment
    ADD CONSTRAINT fkg8rmn2yem9r6alldc5aobidn4 FOREIGN KEY (source_node_id) REFERENCES public.work_schema_node(id);


--
-- Name: carousel_order_item fkga4n22d5wtm8kjag1ryopgthr; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.carousel_order_item
    ADD CONSTRAINT fkga4n22d5wtm8kjag1ryopgthr FOREIGN KEY (assigned_carousel_option_id) REFERENCES public.carousel_option(id);


--
-- Name: work_project_aud fkgcntpgkvpcnf2rcgq0ybyk1he; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_project_aud
    ADD CONSTRAINT fkgcntpgkvpcnf2rcgq0ybyk1he FOREIGN KEY (rev) REFERENCES public.revinfo(rev);


--
-- Name: work_project_series_node_link fkgsfx0wimf78qnop7dfbpvi77y; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_project_series_node_link
    ADD CONSTRAINT fkgsfx0wimf78qnop7dfbpvi77y FOREIGN KEY (work_project_series_id) REFERENCES public.work_project_series(id);


--
-- Name: asset_role fkgxgbtd513etamtoi0w1udtmd1; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.asset_role
    ADD CONSTRAINT fkgxgbtd513etamtoi0w1udtmd1 FOREIGN KEY (type_id) REFERENCES public.asset_role_type(id);


--
-- Name: work_task_type fkh49tbo7ws0cqp9ft5og19snc8; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_task_type
    ADD CONSTRAINT fkh49tbo7ws0cqp9ft5og19snc8 FOREIGN KEY (work_task_type_resource_requirement_id) REFERENCES public.work_task_type_resource_requirement(id);


--
-- Name: role_availability fkh5qf0pciu1s2xm61dpbrqjpe2; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.role_availability
    ADD CONSTRAINT fkh5qf0pciu1s2xm61dpbrqjpe2 FOREIGN KEY (provider_party_role_id) REFERENCES public.provider_role(id);


--
-- Name: work_task_type_closure_aud fkh8gcxekctp5nnfgn9ta1v8c1a; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_task_type_closure_aud
    ADD CONSTRAINT fkh8gcxekctp5nnfgn9ta1v8c1a FOREIGN KEY (rev) REFERENCES public.revinfo(rev);


--
-- Name: static_delivery_allocation_item fkhfst87qjxch53m7cy5sbofbkd; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.static_delivery_allocation_item
    ADD CONSTRAINT fkhfst87qjxch53m7cy5sbofbkd FOREIGN KEY (cycle_subspan_group_id) REFERENCES public.cycle_subspan_group(id);


--
-- Name: work_task_series_unit fkhndu27vsgdwetvcfhy5hujcdh; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_task_series_unit
    ADD CONSTRAINT fkhndu27vsgdwetvcfhy5hujcdh FOREIGN KEY (party_id) REFERENCES public.party(id);


--
-- Name: user_role fkhu4a3dfodlpwpl8griotuej6; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.user_role
    ADD CONSTRAINT fkhu4a3dfodlpwpl8griotuej6 FOREIGN KEY (user_role_type_id) REFERENCES public.user_role_type(id);


--
-- Name: interaction_based_validation fki34gj4j9n0tk7tg9cbgi4xba1; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.interaction_based_validation
    ADD CONSTRAINT fki34gj4j9n0tk7tg9cbgi4xba1 FOREIGN KEY (id) REFERENCES public.delivery_validation_type(id);


--
-- Name: carousel_group fki9125mkf8m7p94b7r3o3ii16s; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.carousel_group
    ADD CONSTRAINT fki9125mkf8m7p94b7r3o3ii16s FOREIGN KEY (work_schema_node_id) REFERENCES public.work_schema_node(id);


--
-- Name: asset_role_type_closure_aud fkiixooy2xqibwhh6hg70qplab9; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.asset_role_type_closure_aud
    ADD CONSTRAINT fkiixooy2xqibwhh6hg70qplab9 FOREIGN KEY (rev) REFERENCES public.revinfo(rev);


--
-- Name: asset fkikbpv6f2v97341nbvvqhnrdp4; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.asset
    ADD CONSTRAINT fkikbpv6f2v97341nbvvqhnrdp4 FOREIGN KEY (owner_id) REFERENCES public.party(id);


--
-- Name: work_schema_closure fkivtjrb78citf7hkmxm9ge7fyy; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_schema_closure
    ADD CONSTRAINT fkivtjrb78citf7hkmxm9ge7fyy FOREIGN KEY (parent_id) REFERENCES public.work_schema_node(id);


--
-- Name: asset_role_type_aud fkiwqbl6hxk462xdrmwurks3kwu; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.asset_role_type_aud
    ADD CONSTRAINT fkiwqbl6hxk462xdrmwurks3kwu FOREIGN KEY (rev) REFERENCES public.revinfo(rev);


--
-- Name: carousel_group_aud fkj5v3du6g50ts7neramfie4x7k; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.carousel_group_aud
    ADD CONSTRAINT fkj5v3du6g50ts7neramfie4x7k FOREIGN KEY (rev) REFERENCES public.revinfo(rev);


--
-- Name: work_task_series_unit_enrollment fkj91dym5oskamuev6wsqhurfl7; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_task_series_unit_enrollment
    ADD CONSTRAINT fkj91dym5oskamuev6wsqhurfl7 FOREIGN KEY (work_project_series_enrollment_id) REFERENCES public.work_project_series_enrollment(id);


--
-- Name: user_role fkjh3rj8e3n5t6vi5n06paxnu8w; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.user_role
    ADD CONSTRAINT fkjh3rj8e3n5t6vi5n06paxnu8w FOREIGN KEY (service_category_id) REFERENCES public.service_category(id);


--
-- Name: asset_role_work_task_suitability fkjme5r8phvix39sb8u5ge7gak4; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.asset_role_work_task_suitability
    ADD CONSTRAINT fkjme5r8phvix39sb8u5ge7gak4 FOREIGN KEY (asset_role_type_id) REFERENCES public.asset_role_type(id);


--
-- Name: work_task_type_closure fkjovvog5dslxdsa915mnyaw6vt; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_task_type_closure
    ADD CONSTRAINT fkjovvog5dslxdsa915mnyaw6vt FOREIGN KEY (child) REFERENCES public.work_task_type(id);


--
-- Name: provider_role_type_closure_aud fkjqcj17em4bt6sd0qts7po2kjl; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.provider_role_type_closure_aud
    ADD CONSTRAINT fkjqcj17em4bt6sd0qts7po2kjl FOREIGN KEY (rev) REFERENCES public.revinfo(rev);


--
-- Name: party_role_relationship_aud fkjwjfrkifx588trgyj3g1bv4xk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.party_role_relationship_aud
    ADD CONSTRAINT fkjwjfrkifx588trgyj3g1bv4xk FOREIGN KEY (rev) REFERENCES public.revinfo(rev);


--
-- Name: work_schema_closure_aud fkk1k2qvk4d425agiqpby441ub9; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_schema_closure_aud
    ADD CONSTRAINT fkk1k2qvk4d425agiqpby441ub9 FOREIGN KEY (rev) REFERENCES public.revinfo(rev);


--
-- Name: role_availability_aud fkk502yhtxvp8qxq00kx16y881g; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.role_availability_aud
    ADD CONSTRAINT fkk502yhtxvp8qxq00kx16y881g FOREIGN KEY (rev) REFERENCES public.revinfo(rev);


--
-- Name: delivery_allocation fkk7q7i8nw77ptauw5fvasfidjf; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.delivery_allocation
    ADD CONSTRAINT fkk7q7i8nw77ptauw5fvasfidjf FOREIGN KEY (work_project_series_schema_id) REFERENCES public.work_project_series_schema(id);


--
-- Name: time_division_aud fkkbfbcbbhtcg79y4eatdttnhcp; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.time_division_aud
    ADD CONSTRAINT fkkbfbcbbhtcg79y4eatdttnhcp FOREIGN KEY (rev) REFERENCES public.revinfo(rev);


--
-- Name: work_schema_closure fkkd6l1j4b440b1i6u4yh005dvf; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_schema_closure
    ADD CONSTRAINT fkkd6l1j4b440b1i6u4yh005dvf FOREIGN KEY (child_id) REFERENCES public.work_schema_node(id);


--
-- Name: party_aud fkkjhflecfqhl2k28wuognn8h5p; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.party_aud
    ADD CONSTRAINT fkkjhflecfqhl2k28wuognn8h5p FOREIGN KEY (rev) REFERENCES public.revinfo(rev);


--
-- Name: work_task_series_unit fkkmyliyy7dh6txljmaxol91loq; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_task_series_unit
    ADD CONSTRAINT fkkmyliyy7dh6txljmaxol91loq FOREIGN KEY (cycle_subspan_id) REFERENCES public.cycle_subspan(id);


--
-- Name: work_task fkktc808n20yblwyaaa1xo1wovf; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_task
    ADD CONSTRAINT fkktc808n20yblwyaaa1xo1wovf FOREIGN KEY (id) REFERENCES public.event_reason(id);


--
-- Name: work_schema_node fkl2j0frjssim8j4jd3mbit7w6b; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_schema_node
    ADD CONSTRAINT fkl2j0frjssim8j4jd3mbit7w6b FOREIGN KEY (work_project_series_schema_id) REFERENCES public.work_project_series_schema(id);


--
-- Name: work_task_series_unit_enrollment fkl82ixth29bbl72lbyottsnbwi; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_task_series_unit_enrollment
    ADD CONSTRAINT fkl82ixth29bbl72lbyottsnbwi FOREIGN KEY (cycle_subspan_id) REFERENCES public.cycle_subspan(id);


--
-- Name: work_task_series_unit_aud fklank1gnaumeyjwd755hns733y; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_task_series_unit_aud
    ADD CONSTRAINT fklank1gnaumeyjwd755hns733y FOREIGN KEY (rev) REFERENCES public.revinfo(rev);


--
-- Name: asset_role_work_task_suitability fklaxtk19vl87ukey5osymw16gl; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.asset_role_work_task_suitability
    ADD CONSTRAINT fklaxtk19vl87ukey5osymw16gl FOREIGN KEY (work_task_type_id) REFERENCES public.work_task_type(id);


--
-- Name: organization_type_closure fklcgq4umyf1it07x54065b3dsy; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.organization_type_closure
    ADD CONSTRAINT fklcgq4umyf1it07x54065b3dsy FOREIGN KEY (parent_id) REFERENCES public.organization_type(id);


--
-- Name: static_delivery_allocation_aud fkldpkvg0pgb6eo2ay9iqpvlthc; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.static_delivery_allocation_aud
    ADD CONSTRAINT fkldpkvg0pgb6eo2ay9iqpvlthc FOREIGN KEY (rev) REFERENCES public.revinfo(rev);


--
-- Name: asset_classification_item fkluftgw5nv7ee26743d4cgii6g; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.asset_classification_item
    ADD CONSTRAINT fkluftgw5nv7ee26743d4cgii6g FOREIGN KEY (asset_id) REFERENCES public.asset(id);


--
-- Name: cycle_layer_aud fklwmbgb4c5ij9w9tcvjvdfng1j; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.cycle_layer_aud
    ADD CONSTRAINT fklwmbgb4c5ij9w9tcvjvdfng1j FOREIGN KEY (rev) REFERENCES public.revinfo(rev);


--
-- Name: calendar fkm56ta0y0ajie98unbkahpl5rq; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.calendar
    ADD CONSTRAINT fkm56ta0y0ajie98unbkahpl5rq FOREIGN KEY (owner_role_id) REFERENCES public.role(id);


--
-- Name: work_task_series_unit fkm65jd5o9ffb9ek7gcphan7s56; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_task_series_unit
    ADD CONSTRAINT fkm65jd5o9ffb9ek7gcphan7s56 FOREIGN KEY (schedule_id) REFERENCES public.schedule(id);


--
-- Name: work_project_series_metric fkm6k9k21v48mh7p0vcdm3qr9c4; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_project_series_metric
    ADD CONSTRAINT fkm6k9k21v48mh7p0vcdm3qr9c4 FOREIGN KEY (build_metric_id) REFERENCES public.build_metric(id);


--
-- Name: resource_requirement_item fkm83gh13bmqaw1gn6r0inoltww; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.resource_requirement_item
    ADD CONSTRAINT fkm83gh13bmqaw1gn6r0inoltww FOREIGN KEY (work_task_type_resource_requirement_id) REFERENCES public.work_task_type_resource_requirement(id);


--
-- Name: carousel_option fkm9toru2elifqe2abo4m9dekmw; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.carousel_option
    ADD CONSTRAINT fkm9toru2elifqe2abo4m9dekmw FOREIGN KEY (work_schema_node_id) REFERENCES public.work_schema_node(id);


--
-- Name: organization_relationship fkmc8bm8h38gpm8hye96eqt0lfl; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.organization_relationship
    ADD CONSTRAINT fkmc8bm8h38gpm8hye96eqt0lfl FOREIGN KEY (parent_id) REFERENCES public.organization(id);


--
-- Name: asset_role_type_closure fkmgf45iepsou85ych44ebfqcpb; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.asset_role_type_closure
    ADD CONSTRAINT fkmgf45iepsou85ych44ebfqcpb FOREIGN KEY (parent_id) REFERENCES public.asset_role_type(id);


--
-- Name: work_project_series_assignment_aud fkmnk5wkel92yh6y1jn2og53qak; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_project_series_assignment_aud
    ADD CONSTRAINT fkmnk5wkel92yh6y1jn2og53qak FOREIGN KEY (rev) REFERENCES public.revinfo(rev);


--
-- Name: organization_type_closure fkmw37tuqfpw2yqpp8a8n7xna4a; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.organization_type_closure
    ADD CONSTRAINT fkmw37tuqfpw2yqpp8a8n7xna4a FOREIGN KEY (child_id) REFERENCES public.organization_type(id);


--
-- Name: knowledge_domain fkn0g5vje0ercqkek5px85qb13i; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.knowledge_domain
    ADD CONSTRAINT fkn0g5vje0ercqkek5px85qb13i FOREIGN KEY (service_category_id) REFERENCES public.service_category(id);


--
-- Name: work_project_series_metric fkn23v6wm0br2lr8i0aty7ksqwq; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_project_series_metric
    ADD CONSTRAINT fkn23v6wm0br2lr8i0aty7ksqwq FOREIGN KEY (cycle_subspan_group_id) REFERENCES public.cycle_subspan_group(id);


--
-- Name: work_task_series_unit_enrollment fkn67lg827guo1617nwe5eflw72; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_task_series_unit_enrollment
    ADD CONSTRAINT fkn67lg827guo1617nwe5eflw72 FOREIGN KEY (party_id) REFERENCES public.party(id);


--
-- Name: work_task_utilization fknb47sf0h6xngd481vfjcftxi4; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_task_utilization
    ADD CONSTRAINT fknb47sf0h6xngd481vfjcftxi4 FOREIGN KEY (work_task_id) REFERENCES public.work_task(id);


--
-- Name: event_attendance_aud fkncvguw6kx7lgmtv3ps53cq7et; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.event_attendance_aud
    ADD CONSTRAINT fkncvguw6kx7lgmtv3ps53cq7et FOREIGN KEY (rev) REFERENCES public.revinfo(rev);


--
-- Name: time_span_aud fknn3w104rpd6q7moxobinoon5n; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.time_span_aud
    ADD CONSTRAINT fknn3w104rpd6q7moxobinoon5n FOREIGN KEY (rev) REFERENCES public.revinfo(rev);


--
-- Name: work_project_series_enrollment_aud fknnxiq5mimuqbmy39msv29a834; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_project_series_enrollment_aud
    ADD CONSTRAINT fknnxiq5mimuqbmy39msv29a834 FOREIGN KEY (rev) REFERENCES public.revinfo(rev);


--
-- Name: cycle_aud fknrnj8majvutc01w7rsqyl4eds; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.cycle_aud
    ADD CONSTRAINT fknrnj8majvutc01w7rsqyl4eds FOREIGN KEY (rev) REFERENCES public.revinfo(rev);


--
-- Name: task_sequence_schema_aud fknsjbmb5heg63w6vv1peh5vs9a; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.task_sequence_schema_aud
    ADD CONSTRAINT fknsjbmb5heg63w6vv1peh5vs9a FOREIGN KEY (rev) REFERENCES public.revinfo(rev);


--
-- Name: work_project_series fknybtgpor5cmjucu8n33ygoyoq; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_project_series
    ADD CONSTRAINT fknybtgpor5cmjucu8n33ygoyoq FOREIGN KEY (work_project_series_assignment_id) REFERENCES public.work_project_series_assignment(id);


--
-- Name: user_role_type_closure fko3iuh4ux7rnhw89y595ykc9gd; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.user_role_type_closure
    ADD CONSTRAINT fko3iuh4ux7rnhw89y595ykc9gd FOREIGN KEY (child_id) REFERENCES public.user_role_type(id);


--
-- Name: work_project_series_metric fkoakndyoqa774jmjcwdiwsxvpx; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_project_series_metric
    ADD CONSTRAINT fkoakndyoqa774jmjcwdiwsxvpx FOREIGN KEY (work_project_series_id) REFERENCES public.work_project_series(id);


--
-- Name: party_graph_node_aud fkod3bkrgftht1sevkrxwihq2t3; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.party_graph_node_aud
    ADD CONSTRAINT fkod3bkrgftht1sevkrxwihq2t3 FOREIGN KEY (rev) REFERENCES public.revinfo(rev);


--
-- Name: asset_role_aud fkohkuumdfcggaqodo0vojal5k0; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.asset_role_aud
    ADD CONSTRAINT fkohkuumdfcggaqodo0vojal5k0 FOREIGN KEY (rev) REFERENCES public.revinfo(rev);


--
-- Name: event fkojc0u9gj7otwthfuodgbvgguk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.event
    ADD CONSTRAINT fkojc0u9gj7otwthfuodgbvgguk FOREIGN KEY (schedule_id) REFERENCES public.schedule(id);


--
-- Name: work_task fkojrme2db3r5rjmbuv1kj4xb8j; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_task
    ADD CONSTRAINT fkojrme2db3r5rjmbuv1kj4xb8j FOREIGN KEY (commissioning_user_id) REFERENCES public.role(id);


--
-- Name: organization_relationship fkorff7yr3ad9cpolcaikmd3l21; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.organization_relationship
    ADD CONSTRAINT fkorff7yr3ad9cpolcaikmd3l21 FOREIGN KEY (child_id) REFERENCES public.organization(id);


--
-- Name: work_project_series_schema_aud fkos424s3rt8ejbdjj607s8bl98; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_project_series_schema_aud
    ADD CONSTRAINT fkos424s3rt8ejbdjj607s8bl98 FOREIGN KEY (rev) REFERENCES public.revinfo(rev);


--
-- Name: asset_role fkoxa0xqdyhl0vr0f6lsbq2uufy; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.asset_role
    ADD CONSTRAINT fkoxa0xqdyhl0vr0f6lsbq2uufy FOREIGN KEY (asset_id) REFERENCES public.asset(id);


--
-- Name: node_cycle_feasibility fkoyp525bwp867hf6ugonvycl65; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.node_cycle_feasibility
    ADD CONSTRAINT fkoyp525bwp867hf6ugonvycl65 FOREIGN KEY (parent_id) REFERENCES public.node_cycle_feasibility(id);


--
-- Name: cycle_layer_item_aud fkpehk720v7mdna3vowjpyv2ffh; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.cycle_layer_item_aud
    ADD CONSTRAINT fkpehk720v7mdna3vowjpyv2ffh FOREIGN KEY (rev) REFERENCES public.revinfo(rev);


--
-- Name: task_sequence_schema_item fkppn9811echgu8876or47mi7bw; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.task_sequence_schema_item
    ADD CONSTRAINT fkppn9811echgu8876or47mi7bw FOREIGN KEY (work_task_type_id) REFERENCES public.work_task_type(id);


--
-- Name: provider_role_type_work_task_type_suitability fkpv668x44etilv7ooad8xj8qxj; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.provider_role_type_work_task_type_suitability
    ADD CONSTRAINT fkpv668x44etilv7ooad8xj8qxj FOREIGN KEY (party_id) REFERENCES public.party(id);


--
-- Name: role_aud fkq02270329rrba8msuv461km7h; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.role_aud
    ADD CONSTRAINT fkq02270329rrba8msuv461km7h FOREIGN KEY (rev) REFERENCES public.revinfo(rev);


--
-- Name: carousel_option fkq046m4c7nt8sfcmcredwvufi1; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.carousel_option
    ADD CONSTRAINT fkq046m4c7nt8sfcmcredwvufi1 FOREIGN KEY (carousel_id) REFERENCES public.carousel(id);


--
-- Name: work_schema_node fkq6dhnri4rshsy9opnptjd4upj; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_schema_node
    ADD CONSTRAINT fkq6dhnri4rshsy9opnptjd4upj FOREIGN KEY (carousel_option_id) REFERENCES public.carousel_option(id);


--
-- Name: provider_role_type_work_task_type_suitability_aud fkq7qj8e9gbhporwoykk1bmrabm; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.provider_role_type_work_task_type_suitability_aud
    ADD CONSTRAINT fkq7qj8e9gbhporwoykk1bmrabm FOREIGN KEY (rev) REFERENCES public.revinfo(rev);


--
-- Name: work_task_type_closure fkq8tm3fq8hgu4wn4btar2lt8ne; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_task_type_closure
    ADD CONSTRAINT fkq8tm3fq8hgu4wn4btar2lt8ne FOREIGN KEY (parent) REFERENCES public.work_task_type(id);


--
-- Name: cycle_subspan_join_aud fkqee0jbd49etaljqyvun8md8lm; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.cycle_subspan_join_aud
    ADD CONSTRAINT fkqee0jbd49etaljqyvun8md8lm FOREIGN KEY (rev) REFERENCES public.revinfo(rev);


--
-- Name: task_sequence_schema_item_aud fkqex33exearcsq0sm5mvcc1rmh; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.task_sequence_schema_item_aud
    ADD CONSTRAINT fkqex33exearcsq0sm5mvcc1rmh FOREIGN KEY (rev) REFERENCES public.revinfo(rev);


--
-- Name: work_project_series_aud fkqihq0b3ejihewvyh4xvmhgc1l; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_project_series_aud
    ADD CONSTRAINT fkqihq0b3ejihewvyh4xvmhgc1l FOREIGN KEY (rev) REFERENCES public.revinfo(rev);


--
-- Name: task_type_classification_item fkql3eadpcpqfd6me86ayd5ac7d; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.task_type_classification_item
    ADD CONSTRAINT fkql3eadpcpqfd6me86ayd5ac7d FOREIGN KEY (work_task_type_id) REFERENCES public.work_task_type(id);


--
-- Name: carousel_group_option fkqm79q5x435bwsg0j5xda1l9iu; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.carousel_group_option
    ADD CONSTRAINT fkqm79q5x435bwsg0j5xda1l9iu FOREIGN KEY (work_project_series_schema_id) REFERENCES public.work_project_series_schema(id);


--
-- Name: asset_aud fkqqve99wsaig7pi1b3oy5u3xto; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.asset_aud
    ADD CONSTRAINT fkqqve99wsaig7pi1b3oy5u3xto FOREIGN KEY (rev) REFERENCES public.revinfo(rev);


--
-- Name: cycle_subspan_join fkr9x9w4lirt5wxewvybd5tmdtd; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.cycle_subspan_join
    ADD CONSTRAINT fkr9x9w4lirt5wxewvybd5tmdtd FOREIGN KEY (cycle_subspan_id) REFERENCES public.cycle_subspan(id);


--
-- Name: asset_classification_item fkrcqacfrib117u09s4h44e7rmd; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.asset_classification_item
    ADD CONSTRAINT fkrcqacfrib117u09s4h44e7rmd FOREIGN KEY (task_type_classification_id) REFERENCES public.task_type_classification(id);


--
-- Name: asset_closure_aud fkrf36v5vl0usy1fl0tx0dpepqj; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.asset_closure_aud
    ADD CONSTRAINT fkrf36v5vl0usy1fl0tx0dpepqj FOREIGN KEY (rev) REFERENCES public.revinfo(rev);


--
-- Name: event_aud fkrrfosb98ci84vcs4b4qj5jl9a; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.event_aud
    ADD CONSTRAINT fkrrfosb98ci84vcs4b4qj5jl9a FOREIGN KEY (rev) REFERENCES public.revinfo(rev);


--
-- Name: work_project_series_node_link fkrsl6v858i8leu66phso55nf6d; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_project_series_node_link
    ADD CONSTRAINT fkrsl6v858i8leu66phso55nf6d FOREIGN KEY (outcome_id) REFERENCES public.cycle_subspan_group(id);


--
-- Name: carousel_order fks2otwpyba03l3d9848h0k0j6d; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.carousel_order
    ADD CONSTRAINT fks2otwpyba03l3d9848h0k0j6d FOREIGN KEY (carousel_group_id) REFERENCES public.carousel_group(id);


--
-- Name: carousel_order_item_aud fks55wrjv2tdw3sxds0ssv554dj; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.carousel_order_item_aud
    ADD CONSTRAINT fks55wrjv2tdw3sxds0ssv554dj FOREIGN KEY (rev) REFERENCES public.revinfo(rev);


--
-- Name: work_task_type fks6n5d3ha9w1sbeuufqv323v91; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_task_type
    ADD CONSTRAINT fks6n5d3ha9w1sbeuufqv323v91 FOREIGN KEY (knowledge_level_id) REFERENCES public.knowledge_level(id);


--
-- Name: carousel_option_aud fksb4eegipikm5exdvu0kxc3nde; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.carousel_option_aud
    ADD CONSTRAINT fksb4eegipikm5exdvu0kxc3nde FOREIGN KEY (rev) REFERENCES public.revinfo(rev);


--
-- Name: calendar_aud fksbaab8dde465qp18cyg5v1nud; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.calendar_aud
    ADD CONSTRAINT fksbaab8dde465qp18cyg5v1nud FOREIGN KEY (rev) REFERENCES public.revinfo(rev);


--
-- Name: work_schema_node fksgc1uidn82fn34j15y07p2gmp; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_schema_node
    ADD CONSTRAINT fksgc1uidn82fn34j15y07p2gmp FOREIGN KEY (carousel_group_id) REFERENCES public.carousel_group(id);


--
-- Name: work_task_series_unit fkslkdkk3ng8jds7aq9kr2pchve; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_task_series_unit
    ADD CONSTRAINT fkslkdkk3ng8jds7aq9kr2pchve FOREIGN KEY (work_task_series_id) REFERENCES public.work_task_series(id);


--
-- Name: work_project_series_schema fksmx99ng30kk1l9vjxiw3wbc7i; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_project_series_schema
    ADD CONSTRAINT fksmx99ng30kk1l9vjxiw3wbc7i FOREIGN KEY (work_task_type_id) REFERENCES public.work_task_type(id);


--
-- Name: asset fksna9pjyjry5plrrylta0rplle; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.asset
    ADD CONSTRAINT fksna9pjyjry5plrrylta0rplle FOREIGN KEY (type_id) REFERENCES public.asset_type(id);


--
-- Name: resource_requirement_item fkt23n7p4l3cb79idnyo5slt11n; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.resource_requirement_item
    ADD CONSTRAINT fkt23n7p4l3cb79idnyo5slt11n FOREIGN KEY (provider_role_type_id) REFERENCES public.provider_role_type(id);


--
-- Name: work_project_series_node_link fkt9j7w4iqa6se1gwfedo41pxf; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.work_project_series_node_link
    ADD CONSTRAINT fkt9j7w4iqa6se1gwfedo41pxf FOREIGN KEY (queue_tree_node_id) REFERENCES public.queue_tree_node(id);


--
-- Name: task_type_classification fktbtdroa6eokg6isb4ydy7og8q; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.task_type_classification
    ADD CONSTRAINT fktbtdroa6eokg6isb4ydy7og8q FOREIGN KEY (feasibility_report_id) REFERENCES public.feasibility_report(id);


--
-- Name: cycle_subspan_group_snapshot fktdiq4fi1q17xv6hrtvhatdt3a; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.cycle_subspan_group_snapshot
    ADD CONSTRAINT fktdiq4fi1q17xv6hrtvhatdt3a FOREIGN KEY (feasibility_report_id) REFERENCES public.feasibility_report(id);


--
-- Name: role_availability fktj8nswtl5a9vuy8j0nojmnkve; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.role_availability
    ADD CONSTRAINT fktj8nswtl5a9vuy8j0nojmnkve FOREIGN KEY (cycle_subspan_id) REFERENCES public.cycle_subspan(id);


--
-- Name: bandwidth_feasibility_layer_item fktk9x6ixxq5eifwc90jvncmgao; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.bandwidth_feasibility_layer_item
    ADD CONSTRAINT fktk9x6ixxq5eifwc90jvncmgao FOREIGN KEY (bandwidth_feasibility_layer_id) REFERENCES public.bandwidth_feasibility_layer(id);


--
-- Name: provider_role_type_closure fkyalte5iurty4d5iwxvippqiu; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.provider_role_type_closure
    ADD CONSTRAINT fkyalte5iurty4d5iwxvippqiu FOREIGN KEY (parent_id) REFERENCES public.provider_role_type(id);


--
-- PostgreSQL database dump complete
--

