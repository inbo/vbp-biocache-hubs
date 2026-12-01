package au.org.ala.biocache.hubs

import ch.qos.logback.classic.Level
import ch.qos.logback.classic.Logger
import ch.qos.logback.classic.LoggerContext
import ch.qos.logback.classic.spi.ILoggingEvent
import ch.qos.logback.core.read.ListAppender
import spock.lang.Specification

class UnrecognisedRecordLogFilterSpec extends Specification {

    LoggerContext context
    Logger logger
    ListAppender<ILoggingEvent> appender

    def setup() {
        context = new LoggerContext()
        def filter = new UnrecognisedRecordLogFilter()
        filter.context = context
        filter.start()
        context.addTurboFilter(filter)

        appender = new ListAppender<>()
        appender.context = context
        appender.start()
        logger = context.getLogger(UnrecognisedRecordLogFilter.WEB_SERVICE_LOGGER)
        logger.level = Level.DEBUG
        logger.addAppender(appender)
    }

    def "Unrecognised recordUUID error from WebService is logged as a warning"() {
        when:
        logger.error('Request failed with response: {"message":"Unrecognised recordUUID"}')

        then:
        appender.list.size() == 1
        appender.list[0].level == Level.WARN
        appender.list[0].formattedMessage == 'Request failed with response: {"message":"Unrecognised recordUUID"}'
    }

    def "other errors are left untouched"() {
        when:
        logger.error('Request failed with response: {"message":"Something else"}')
        context.getLogger('other.Logger').with {
            addAppender(appender)
            error('Unrecognised recordUUID')
        }

        then:
        appender.list*.level == [Level.ERROR, Level.ERROR]
    }
}
