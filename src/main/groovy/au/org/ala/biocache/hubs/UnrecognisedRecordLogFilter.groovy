package au.org.ala.biocache.hubs

import ch.qos.logback.classic.Level
import groovy.transform.CompileStatic
import ch.qos.logback.classic.Logger
import ch.qos.logback.classic.turbo.TurboFilter
import ch.qos.logback.core.spi.FilterReply
import org.slf4j.Marker

/**
 * ala-ws-plugin's WebService logs every failed request at ERROR level
 * ("Request failed with response: ..."). When biocache-service answers with
 * "Unrecognised recordUUID" (unknown or deleted record) that is expected, so this
 * filter re-logs that specific message at WARN and suppresses the ERROR.
 *
 * Not registered from code: declare it in the deployment's logback.xml with
 * {@code <turboFilter class="au.org.ala.biocache.hubs.UnrecognisedRecordLogFilter"/>}
 * so it survives logback reconfiguration.
 */
@CompileStatic
class UnrecognisedRecordLogFilter extends TurboFilter {

    static final String WEB_SERVICE_LOGGER = 'au.org.ala.ws.service.WebService'
    static final String MARKER_TEXT = 'Unrecognised recordUUID'

    @Override
    FilterReply decide(Marker marker, Logger logger, Level level, String format, Object[] params, Throwable t) {
        if (level == Level.ERROR && format?.contains(MARKER_TEXT) && logger.name == WEB_SERVICE_LOGGER) {
            logger.warn(marker, format, params)
            return FilterReply.DENY
        }
        return FilterReply.NEUTRAL
    }
}
