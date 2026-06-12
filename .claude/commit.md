# Git Commit Message Convention

Every commit must follow the format below:

## Format

```
<Subject: one sentence summarizing the change, max 50 characters>

- <Bullet point describing change 1>
- <Bullet point describing change 2>
- <Bullet point describing change 3>
```

## Rules

1. **Subject**: Summarize the core of the commit in a single sentence, **no more than 50 characters**.
2. **Body**: Leave one blank line after the subject, then list everything done in this commit as bullet points.
3. **No attribution**: Do not include any author info (e.g. `Co-Authored-By`, `Generated with`, etc.).
4. Write the subject in the imperative mood, focusing on *what* was done; leave the details to the bullet points.

## Example

```
Add weather forecast caching

- Add WeatherCacheDataSource backed by Room
- Switch ForecastRepository to an offline-first strategy
- Add corresponding repository unit tests
```
