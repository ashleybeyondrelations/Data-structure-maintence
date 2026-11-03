"""Case-insensitive literal quick search, independent of a key's SQL collation."""
def contains(expression):
 # Convert binary projections before LOWER: LOWER(binary) leaves bytes unchanged.
 # Keep record identity comparisons and explicit production predicates untouched.
 return 'LOWER(CONVERT('+expression+' USING utf8mb4)) LIKE LOWER(CONVERT(%s USING utf8mb4))'
def pattern(value):return '%'+value.replace('\\','\\\\').replace('%','\\%').replace('_','\\_')+'%'
