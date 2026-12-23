## Summary

What does this change do, and why?

## Type of change

- [ ] Bug fix
- [ ] New detection signature
- [ ] Documentation
- [ ] Build or tooling

## Verification

Describe how you tested it. Include the build command output if relevant.

```bash
python -I tools/build.py
```

## Checklist

- [ ] The code compiles against JDK 8
- [ ] No new runtime dependencies were added
- [ ] Detection logic remains read-only and stops on lockout signals
- [ ] Documentation was updated where behaviour changed