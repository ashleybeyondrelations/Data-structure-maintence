"""Metadata category for ordinary and shared Studio toolbar tools."""
FIELD='AZ1312A090'
SHARED_TOOLBAR='AZ1312STUDIO'
def category(row):
 values=row.get('strings') or []
 return (str(values[90]).strip().upper() if len(values)>90 else '') or 'TOOLBAR'
