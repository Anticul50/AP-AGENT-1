# Android transport adapter: no browser impersonation or challenge bypass.
from .public_http import get

def download_search_html(url, timeout_sec, max_bytes=512*1024):
    if timeout_sec <= 0: raise ValueError('Expired budget')
    with get(url, timeout=timeout_sec, stream=True, allow_redirects=False) as response:
        body=bytearray()
        for chunk in response.iter_content(8192):
            body.extend(chunk)
            if len(body)>max_bytes: raise ValueError('Response too large')
        return response.status_code, bytes(body)
