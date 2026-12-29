--
-- PostgreSQL database dump
--

\restrict 8E2HPw3V7OXqBgWuNAbtQiftJcf2813cGrrC8aKMA3AFFKu9xblUfXh0HP3ec2E

-- Dumped from database version 18.6
-- Dumped by pg_dump version 18.6

-- Started on 2026-12-29 15:22:28

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET transaction_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

SET default_table_access_method = heap;

--
-- TOC entry 224 (class 1259 OID 24693)
-- Name: categories; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.categories (
    id bigint NOT NULL,
    name character varying(255) CONSTRAINT categories_category_not_null NOT NULL,
    is_global boolean DEFAULT true NOT NULL,
    user_id bigint,
    CONSTRAINT chk_categories_name_not_empty CHECK ((TRIM(BOTH FROM name) <> ''::text)),
    CONSTRAINT chk_categories_owner CHECK ((((is_global = true) AND (user_id IS NULL)) OR ((is_global = false) AND (user_id IS NOT NULL))))
);


--
-- TOC entry 223 (class 1259 OID 24692)
-- Name: categories_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.categories_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 5022 (class 0 OID 0)
-- Dependencies: 223
-- Name: categories_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.categories_id_seq OWNED BY public.categories.id;


--
-- TOC entry 233 (class 1259 OID 33061)
-- Name: imports; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.imports (
    id bigint NOT NULL,
    filename character varying(255) NOT NULL,
    bank character varying(255) NOT NULL,
    user_id bigint NOT NULL,
    imported_at timestamp with time zone NOT NULL
);


--
-- TOC entry 232 (class 1259 OID 33060)
-- Name: imports_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.imports_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 5023 (class 0 OID 0)
-- Dependencies: 232
-- Name: imports_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.imports_id_seq OWNED BY public.imports.id;


--
-- TOC entry 231 (class 1259 OID 32986)
-- Name: rule_application_changes; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.rule_application_changes (
    id bigint NOT NULL,
    user_id bigint NOT NULL,
    transaction_id bigint NOT NULL,
    previous_category_id bigint,
    previous_classification_source character varying(20) CONSTRAINT rule_application_changes_previous_classification_sourc_not_null NOT NULL,
    CONSTRAINT rule_application_changes_previous_classification_source_check CHECK (((previous_classification_source)::text = ANY ((ARRAY['UNCATEGORIZED'::character varying, 'MANUAL'::character varying, 'RULE'::character varying, 'ML'::character varying])::text[])))
);


--
-- TOC entry 230 (class 1259 OID 32985)
-- Name: rule_application_changes_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.rule_application_changes_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 5024 (class 0 OID 0)
-- Dependencies: 230
-- Name: rule_application_changes_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.rule_application_changes_id_seq OWNED BY public.rule_application_changes.id;


--
-- TOC entry 229 (class 1259 OID 32920)
-- Name: rule_conditions; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.rule_conditions (
    id bigint NOT NULL,
    rule_id bigint NOT NULL,
    field character varying(30) NOT NULL,
    operator character varying(30) NOT NULL,
    value character varying(255) NOT NULL,
    CONSTRAINT chk_rule_conditions_field_operator CHECK (((((field)::text = 'CONCEPT'::text) AND ((operator)::text = ANY ((ARRAY['CONTAINS'::character varying, 'NOT_CONTAINS'::character varying, 'EQUALS'::character varying, 'NOT_EQUALS'::character varying, 'STARTS_WITH'::character varying, 'ENDS_WITH'::character varying])::text[]))) OR (((field)::text = 'AMOUNT'::text) AND ((operator)::text = ANY ((ARRAY['EQUALS'::character varying, 'NOT_EQUALS'::character varying, 'GREATER_THAN'::character varying, 'LESS_THAN'::character varying, 'GREATER_OR_EQUAL'::character varying, 'LESS_OR_EQUAL'::character varying])::text[]))) OR (((field)::text = 'DATE'::text) AND ((operator)::text = ANY ((ARRAY['EQUALS'::character varying, 'NOT_EQUALS'::character varying, 'BEFORE'::character varying, 'AFTER'::character varying, 'BEFORE_OR_EQUAL'::character varying, 'AFTER_OR_EQUAL'::character varying])::text[]))))),
    CONSTRAINT chk_rule_conditions_value_not_empty CHECK ((TRIM(BOTH FROM value) <> ''::text))
);


--
-- TOC entry 228 (class 1259 OID 32919)
-- Name: rule_conditions_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.rule_conditions_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 5025 (class 0 OID 0)
-- Dependencies: 228
-- Name: rule_conditions_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.rule_conditions_id_seq OWNED BY public.rule_conditions.id;


--
-- TOC entry 227 (class 1259 OID 32890)
-- Name: rules; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.rules (
    id bigint NOT NULL,
    user_id bigint NOT NULL,
    category_id bigint NOT NULL,
    match_type character varying(10) DEFAULT 'AND'::character varying NOT NULL,
    priority integer NOT NULL,
    enabled boolean DEFAULT true NOT NULL,
    CONSTRAINT chk_rules_match_type CHECK (((match_type)::text = ANY ((ARRAY['AND'::character varying, 'OR'::character varying])::text[]))),
    CONSTRAINT chk_rules_priority CHECK ((priority >= 0))
);


--
-- TOC entry 226 (class 1259 OID 32889)
-- Name: rules_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.rules_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 5026 (class 0 OID 0)
-- Dependencies: 226
-- Name: rules_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.rules_id_seq OWNED BY public.rules.id;


--
-- TOC entry 222 (class 1259 OID 16476)
-- Name: transactions; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.transactions (
    id bigint NOT NULL,
    concept character varying(255) NOT NULL,
    date date NOT NULL,
    amount numeric(12,2) NOT NULL,
    import_id bigint NOT NULL,
    category_id bigint,
    classification_source character varying(20) DEFAULT 'UNCATEGORIZED'::character varying NOT NULL,
    CONSTRAINT chk_transactions_concept_not_empty CHECK ((TRIM(BOTH FROM concept) <> ''::text)),
    CONSTRAINT transactions_classification_source_check CHECK (((classification_source)::text = ANY ((ARRAY['UNCATEGORIZED'::character varying, 'MANUAL'::character varying, 'RULE'::character varying, 'ML'::character varying])::text[])))
);


--
-- TOC entry 221 (class 1259 OID 16475)
-- Name: transactions_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.transactions_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 5027 (class 0 OID 0)
-- Dependencies: 221
-- Name: transactions_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.transactions_id_seq OWNED BY public.transactions.id;


--
-- TOC entry 225 (class 1259 OID 24741)
-- Name: user_categories; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.user_categories (
    user_id bigint NOT NULL,
    category_id bigint NOT NULL
);


--
-- TOC entry 234 (class 1259 OID 33251)
-- Name: user_dashboard_imports; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.user_dashboard_imports (
    user_id bigint NOT NULL,
    import_id bigint NOT NULL,
    "position" integer NOT NULL,
    CONSTRAINT user_dashboard_imports_position_check CHECK (("position" >= 0))
);


--
-- TOC entry 220 (class 1259 OID 16394)
-- Name: users; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.users (
    id bigint NOT NULL,
    username character varying(255) NOT NULL,
    password character varying(255) NOT NULL,
    mail character varying(255) NOT NULL,
    name character varying(255),
    surname character varying(255),
    birthday date,
    token_version bigint DEFAULT 0 NOT NULL,
    CONSTRAINT chk_users_mail_not_empty CHECK ((TRIM(BOTH FROM mail) <> ''::text)),
    CONSTRAINT chk_users_token_version CHECK ((token_version >= 0)),
    CONSTRAINT chk_users_username_not_empty CHECK ((TRIM(BOTH FROM username) <> ''::text))
);


--
-- TOC entry 219 (class 1259 OID 16393)
-- Name: users_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.users_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 5028 (class 0 OID 0)
-- Dependencies: 219
-- Name: users_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.users_id_seq OWNED BY public.users.id;


--
-- TOC entry 4797 (class 2604 OID 24696)
-- Name: categories id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.categories ALTER COLUMN id SET DEFAULT nextval('public.categories_id_seq'::regclass);


--
-- TOC entry 4804 (class 2604 OID 33064)
-- Name: imports id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.imports ALTER COLUMN id SET DEFAULT nextval('public.imports_id_seq'::regclass);


--
-- TOC entry 4803 (class 2604 OID 32989)
-- Name: rule_application_changes id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.rule_application_changes ALTER COLUMN id SET DEFAULT nextval('public.rule_application_changes_id_seq'::regclass);


--
-- TOC entry 4802 (class 2604 OID 32923)
-- Name: rule_conditions id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.rule_conditions ALTER COLUMN id SET DEFAULT nextval('public.rule_conditions_id_seq'::regclass);


--
-- TOC entry 4799 (class 2604 OID 32893)
-- Name: rules id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.rules ALTER COLUMN id SET DEFAULT nextval('public.rules_id_seq'::regclass);


--
-- TOC entry 4795 (class 2604 OID 16479)
-- Name: transactions id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.transactions ALTER COLUMN id SET DEFAULT nextval('public.transactions_id_seq'::regclass);


--
-- TOC entry 4793 (class 2604 OID 16421)
-- Name: users id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.users ALTER COLUMN id SET DEFAULT nextval('public.users_id_seq'::regclass);


--
-- TOC entry 4829 (class 2606 OID 24700)
-- Name: categories categories_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.categories
    ADD CONSTRAINT categories_pkey PRIMARY KEY (id);


--
-- TOC entry 4852 (class 2606 OID 33073)
-- Name: imports imports_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.imports
    ADD CONSTRAINT imports_pkey PRIMARY KEY (id);


--
-- TOC entry 4847 (class 2606 OID 32996)
-- Name: rule_application_changes rule_application_changes_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.rule_application_changes
    ADD CONSTRAINT rule_application_changes_pkey PRIMARY KEY (id);


--
-- TOC entry 4849 (class 2606 OID 32998)
-- Name: rule_application_changes rule_application_changes_transaction_id_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.rule_application_changes
    ADD CONSTRAINT rule_application_changes_transaction_id_key UNIQUE (transaction_id);


--
-- TOC entry 4843 (class 2606 OID 32932)
-- Name: rule_conditions rule_conditions_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.rule_conditions
    ADD CONSTRAINT rule_conditions_pkey PRIMARY KEY (id);


--
-- TOC entry 4840 (class 2606 OID 32908)
-- Name: rules rules_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.rules
    ADD CONSTRAINT rules_pkey PRIMARY KEY (id);


--
-- TOC entry 4827 (class 2606 OID 16488)
-- Name: transactions transactions_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.transactions
    ADD CONSTRAINT transactions_pkey PRIMARY KEY (id);


--
-- TOC entry 4832 (class 2606 OID 32842)
-- Name: categories uq_categories_name_x_user; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.categories
    ADD CONSTRAINT uq_categories_name_x_user UNIQUE NULLS NOT DISTINCT (name, user_id);


--
-- TOC entry 4835 (class 2606 OID 24747)
-- Name: user_categories user_categories_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.user_categories
    ADD CONSTRAINT user_categories_pkey PRIMARY KEY (user_id, category_id);


--
-- TOC entry 4855 (class 2606 OID 33259)
-- Name: user_dashboard_imports user_dashboard_imports_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.user_dashboard_imports
    ADD CONSTRAINT user_dashboard_imports_pkey PRIMARY KEY (user_id, import_id);


--
-- TOC entry 4819 (class 2606 OID 16434)
-- Name: users users_mail_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_mail_key UNIQUE (mail);


--
-- TOC entry 4821 (class 2606 OID 16423)
-- Name: users users_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_pkey PRIMARY KEY (id);


--
-- TOC entry 4823 (class 2606 OID 16437)
-- Name: users users_username_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_username_key UNIQUE (username);


--
-- TOC entry 4830 (class 1259 OID 33275)
-- Name: idx_categories_user_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_categories_user_id ON public.categories USING btree (user_id);


--
-- TOC entry 4850 (class 1259 OID 33273)
-- Name: idx_imports_user_imported_at_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_imports_user_imported_at_id ON public.imports USING btree (user_id, imported_at DESC, id DESC);


--
-- TOC entry 4844 (class 1259 OID 33015)
-- Name: idx_rule_application_changes_previous_category_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_rule_application_changes_previous_category_id ON public.rule_application_changes USING btree (previous_category_id);


--
-- TOC entry 4845 (class 1259 OID 33014)
-- Name: idx_rule_application_changes_user_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_rule_application_changes_user_id ON public.rule_application_changes USING btree (user_id);


--
-- TOC entry 4841 (class 1259 OID 32941)
-- Name: idx_rule_conditions_rule_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_rule_conditions_rule_id ON public.rule_conditions USING btree (rule_id);


--
-- TOC entry 4836 (class 1259 OID 32940)
-- Name: idx_rules_category_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_rules_category_id ON public.rules USING btree (category_id);


--
-- TOC entry 4837 (class 1259 OID 32938)
-- Name: idx_rules_user_enabled_priority; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_rules_user_enabled_priority ON public.rules USING btree (user_id, enabled, priority, id);


--
-- TOC entry 4838 (class 1259 OID 32939)
-- Name: idx_rules_user_priority; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_rules_user_priority ON public.rules USING btree (user_id, priority, id);


--
-- TOC entry 4824 (class 1259 OID 33274)
-- Name: idx_transactions_category_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_transactions_category_id ON public.transactions USING btree (category_id);


--
-- TOC entry 4825 (class 1259 OID 16495)
-- Name: idx_transactions_import_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_transactions_import_id ON public.transactions USING btree (import_id);


--
-- TOC entry 4833 (class 1259 OID 33276)
-- Name: idx_user_categories_category_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_user_categories_category_id ON public.user_categories USING btree (category_id);


--
-- TOC entry 4853 (class 1259 OID 33277)
-- Name: idx_user_dashboard_imports_import_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_user_dashboard_imports_import_id ON public.user_dashboard_imports USING btree (import_id);


--
-- TOC entry 4858 (class 2606 OID 32835)
-- Name: categories fk_categories_user; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.categories
    ADD CONSTRAINT fk_categories_user FOREIGN KEY (user_id) REFERENCES public.users(id) ON DELETE CASCADE;


--
-- TOC entry 4863 (class 2606 OID 32933)
-- Name: rule_conditions fk_rule_conditions_rule; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.rule_conditions
    ADD CONSTRAINT fk_rule_conditions_rule FOREIGN KEY (rule_id) REFERENCES public.rules(id) ON DELETE CASCADE;


--
-- TOC entry 4861 (class 2606 OID 32914)
-- Name: rules fk_rules_category; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.rules
    ADD CONSTRAINT fk_rules_category FOREIGN KEY (category_id) REFERENCES public.categories(id) ON DELETE CASCADE;


--
-- TOC entry 4862 (class 2606 OID 32909)
-- Name: rules fk_rules_user; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.rules
    ADD CONSTRAINT fk_rules_user FOREIGN KEY (user_id) REFERENCES public.users(id) ON DELETE CASCADE;


--
-- TOC entry 4856 (class 2606 OID 32778)
-- Name: transactions fk_transactions_category; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.transactions
    ADD CONSTRAINT fk_transactions_category FOREIGN KEY (category_id) REFERENCES public.categories(id);


--
-- TOC entry 4857 (class 2606 OID 33079)
-- Name: transactions fk_transactions_import; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.transactions
    ADD CONSTRAINT fk_transactions_import FOREIGN KEY (import_id) REFERENCES public.imports(id) ON DELETE CASCADE;


--
-- TOC entry 4867 (class 2606 OID 33074)
-- Name: imports imports_user_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.imports
    ADD CONSTRAINT imports_user_id_fkey FOREIGN KEY (user_id) REFERENCES public.users(id) ON DELETE CASCADE;


--
-- TOC entry 4864 (class 2606 OID 33009)
-- Name: rule_application_changes rule_application_changes_previous_category_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.rule_application_changes
    ADD CONSTRAINT rule_application_changes_previous_category_id_fkey FOREIGN KEY (previous_category_id) REFERENCES public.categories(id) ON DELETE RESTRICT;


--
-- TOC entry 4865 (class 2606 OID 33004)
-- Name: rule_application_changes rule_application_changes_transaction_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.rule_application_changes
    ADD CONSTRAINT rule_application_changes_transaction_id_fkey FOREIGN KEY (transaction_id) REFERENCES public.transactions(id) ON DELETE CASCADE;


--
-- TOC entry 4866 (class 2606 OID 32999)
-- Name: rule_application_changes rule_application_changes_user_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.rule_application_changes
    ADD CONSTRAINT rule_application_changes_user_id_fkey FOREIGN KEY (user_id) REFERENCES public.users(id) ON DELETE CASCADE;


--
-- TOC entry 4859 (class 2606 OID 24753)
-- Name: user_categories user_categories_category_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.user_categories
    ADD CONSTRAINT user_categories_category_id_fkey FOREIGN KEY (category_id) REFERENCES public.categories(id) ON DELETE CASCADE;


--
-- TOC entry 4860 (class 2606 OID 24748)
-- Name: user_categories user_categories_user_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.user_categories
    ADD CONSTRAINT user_categories_user_id_fkey FOREIGN KEY (user_id) REFERENCES public.users(id) ON DELETE CASCADE;


--
-- TOC entry 4868 (class 2606 OID 33265)
-- Name: user_dashboard_imports user_dashboard_imports_import_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.user_dashboard_imports
    ADD CONSTRAINT user_dashboard_imports_import_id_fkey FOREIGN KEY (import_id) REFERENCES public.imports(id) ON DELETE CASCADE;


--
-- TOC entry 4869 (class 2606 OID 33260)
-- Name: user_dashboard_imports user_dashboard_imports_user_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.user_dashboard_imports
    ADD CONSTRAINT user_dashboard_imports_user_id_fkey FOREIGN KEY (user_id) REFERENCES public.users(id) ON DELETE CASCADE;


-- Completed on 2026-12-29 15:22:30

--
-- PostgreSQL database dump complete
--

\unrestrict 8E2HPw3V7OXqBgWuNAbtQiftJcf2813cGrrC8aKMA3AFFKu9xblUfXh0HP3ec2E

