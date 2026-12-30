#!/usr/bin/env python3
"""Prints every test of the last run and its result, one per line."""
import glob
import re
import xml.etree.ElementTree as ET

lines = []
for suite in ('test', 'integrationTest'):
    for file in glob.glob(f'build/test-results/{suite}/**/*.xml', recursive=True):
        for case in ET.parse(file).iter('testcase'):
            if case.find('failure') is not None or case.find('error') is not None:
                result = 'FAILED'
            elif case.find('skipped') is not None:
                result = 'SKIPPED'
            else:
                result = 'PASSED'
            # keep only the number of a parameterized test: some have random values in the name
            name = re.sub(r'\[(\d+): .*\]$', r'[\1]', case.get('name'), flags=re.DOTALL)
            lines.append(f"{suite} {case.get('classname')} {name} {result}")
print('\n'.join(sorted(lines)))
