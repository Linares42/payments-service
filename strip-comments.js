#!/usr/bin/env node
// Git clean filter: strips Java comments before staging.
// Configured in .gitattributes + git config filter.strip-comments.clean
// Working tree keeps comments; what's committed (and pushed) is clean.

const chunks = [];
process.stdin.on('data', chunk => chunks.push(chunk));
process.stdin.on('end', () => {
    const input = Buffer.concat(chunks).toString('utf8');
    process.stdout.write(stripJavaComments(input));
});

function stripJavaComments(src) {
    let result = '';
    let i = 0;
    while (i < src.length) {
        // String literal — pass through intact (avoids stripping // in "http://...")
        if (src[i] === '"') {
            result += src[i++];
            while (i < src.length && src[i] !== '"') {
                if (src[i] === '\\') result += src[i++];
                result += src[i++];
            }
            if (i < src.length) result += src[i++];
        // Text block (Java 15+) — pass through intact
        } else if (src[i] === '"' && src[i+1] === '"' && src[i+2] === '"') {
            result += src[i++] + src[i++] + src[i++];
            while (i < src.length && !(src[i] === '"' && src[i+1] === '"' && src[i+2] === '"')) {
                result += src[i++];
            }
            result += src[i++] + src[i++] + src[i++];
        // Char literal
        } else if (src[i] === "'") {
            result += src[i++];
            while (i < src.length && src[i] !== "'") {
                if (src[i] === '\\') result += src[i++];
                result += src[i++];
            }
            if (i < src.length) result += src[i++];
        // Single-line comment //
        } else if (src[i] === '/' && src[i+1] === '/') {
            while (i < src.length && src[i] !== '\n') i++;
        // Block comment /* ... */
        } else if (src[i] === '/' && src[i+1] === '*') {
            i += 2;
            while (i < src.length && !(src[i] === '*' && src[i+1] === '/')) i++;
            i += 2;
        } else {
            result += src[i++];
        }
    }
    // Collapse 3+ consecutive blank lines into 2
    return result.replace(/(\r?\n[ \t]*){3,}/g, '\n\n').trimEnd() + '\n';
}
