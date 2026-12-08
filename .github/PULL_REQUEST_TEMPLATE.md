## Summary

Describe what this pull request changes and why.

Closes #

## Type of Change

- [ ] Bug fix (`fix`)
- [ ] New feature (`feat`)
- [ ] Refactor / performance (`refactor` / `perf`)
- [ ] Tests (`test`)
- [ ] Documentation (`docs`)

## Verification Checklist

- [ ] `mvn -B clean test package` passes locally with zero failures
- [ ] PreparedStatements used for all SQL queries (no string concatenation)
- [ ] CSRF token included on all new `POST`/`PUT`/`DELETE` forms and AJAX calls
- [ ] JSP output escapes user content via `<c:out>` or `HtmlUtils`
- [ ] Javadocs added for new public classes and methods
