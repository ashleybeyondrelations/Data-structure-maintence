"""Normalize authored SQL text without changing interior formatting or key codecs."""
import re

def is_text(sql_type):return bool(re.match(r'^(?:char|varchar|tinytext|text|mediumtext|longtext)\b',str(sql_type).strip(),re.I))
def clean(value):return value.strip() if isinstance(value,str) else value
def sql_value(value,sql_type):return clean(value) if is_text(sql_type) else value
def columns(values,column_types):return {name:sql_value(value,column_types.get(name,'')) for name,value in values.items()}
