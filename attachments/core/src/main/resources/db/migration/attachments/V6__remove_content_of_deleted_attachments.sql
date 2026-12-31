-- Content of attachments that are deleted for good.

-- PostgreSQL keeps a large object when the row that refers to it is deleted, and so does Hibernate.
-- The triggers remove it. They do not react to a change of 'binary_data': when new content is
-- uploaded, attachment_version takes over the large object of attachment_binary.
CREATE FUNCTION unlink_attachment_content() RETURNS TRIGGER
    LANGUAGE plpgsql AS
$$
BEGIN
    PERFORM lo_unlink(OLD.binary_data);
    RETURN NULL;
END;
$$;

CREATE TRIGGER trg_attachment_binary_unlink_content
    AFTER DELETE
    ON attachment_binary
    FOR EACH ROW
EXECUTE FUNCTION unlink_attachment_content();

CREATE TRIGGER trg_attachment_version_unlink_content
    AFTER DELETE
    ON attachment_version
    FOR EACH ROW
EXECUTE FUNCTION unlink_attachment_content();
